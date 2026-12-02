import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.Toolkit;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.StringSelection;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.StringTokenizer;

import javax.swing.JComponent;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JViewport;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.ToolTipManager;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableColumnModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableColumn;
import javax.swing.table.TableColumnModel;

public class LogTable extends JTable implements FocusListener, ActionListener
{
    private static final long             serialVersionUID = 1L;

    LogFilterMain                         m_LogFilterMain;
    ILogParser                            m_iLogParser;
    String                                m_strHighlight;
    String                                m_strAdbPath;
    String                                m_strPidShow;
    String                                m_strTidShow;
    String                                m_strTagShow;
    String                                m_strTagRemove;
    String                                m_strFilterRemove;
    String                                m_strFilterFind;
    float                                 m_fFontSize;
    boolean                               m_bAltPressed;
    int                                   m_nTagLength;
    boolean[]                             m_arbShow;

    public LogTable(LogFilterTableModel tablemodel, LogFilterMain filterMain)
    {
        super(tablemodel);
        m_LogFilterMain = filterMain;
        m_strHighlight       = "";
        m_strAdbPath         = "";
        m_strPidShow         = "";
        m_strTidShow         = "";
        m_strTagShow         = "";
        m_strTagRemove       = "";
        m_strFilterRemove    = "";
        m_strFilterFind      = "";
        m_nTagLength         = 0;
        m_arbShow            = new boolean[LogFilterTableModel.COMUMN_MAX];
        init();
        setColumnWidth();
    }

    public void changeSelection( int rowIndex, int columnIndex, boolean toggle, boolean extend )
    {
        if(rowIndex < 0 ) rowIndex = 0;
        if(rowIndex > getRowCount() - 1) rowIndex = getRowCount() - 1;
        super.changeSelection(rowIndex, columnIndex, toggle, extend);
//        if(getAutoscrolls())
        showRow(rowIndex);
    }

    public void changeSelection( int rowIndex, int columnIndex, boolean toggle, boolean extend, boolean bMove )
    {
        if(rowIndex < 0 ) rowIndex = 0;
        if(rowIndex > getRowCount() - 1) rowIndex = getRowCount() - 1;
        super.changeSelection(rowIndex, columnIndex, toggle, extend);
//        if(getAutoscrolls())
        if(bMove)
            showRow(rowIndex);
    }

    private void init() {
        KeyStroke copy = KeyStroke.getKeyStroke(KeyEvent.VK_C,ActionEvent.CTRL_MASK,false);
        registerKeyboardAction(this,"Copy",copy,JComponent.WHEN_FOCUSED);

        addFocusListener( this );
        setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
//        setTableHeader(createTableHeader());
//        getTableHeader().setReorderingAllowed(false);
        
        m_fFontSize = 12;
        setOpaque(false);

        // 표 스타일 : 격자선 없이 줄무늬, 평평한 머리글
        setShowGrid(false);
        setIntercellSpacing(new java.awt.Dimension(0, 0));
        setSelectionBackground(FlatUI.SELECT);
        getTableHeader().setDefaultRenderer(new FlatUI.HeaderRenderer());
        getTableHeader().setBackground(FlatUI.BG);
        setAutoscrolls(false);
//        setRequestFocusEnabled(false);

//        setGridColor(TABLE_GRID_COLOR);
        setIntercellSpacing(new Dimension(0, 0));
        // turn off grid painting as we'll handle this manually in order to paint
        // grid lines over the entire viewport.
        setShowGrid(false);
        setSelectionBackground(Color.LIGHT_GRAY);
        
        for(int iIndex = 0; iIndex < getColumnCount(); iIndex++)
        {
            getColumnModel().getColumn(iIndex).setCellRenderer(new LogCellRenderer());
        }
        
        /* Table 의 헤더 높이를 설정한다. (Header 넓이 조절 시 오류가 존재하여 주석 처리)
        int desiredHeight = 22;
        getTableHeader().setPreferredSize(new Dimension(getColumnModel().getTotalColumnWidth(), desiredHeight));
		*/

        addMouseListener(new MouseAdapter()
        {
            public void mouseClicked( MouseEvent e )
            {
                Point p = e.getPoint();
                int row = rowAtPoint( p );
                if ( SwingUtilities.isLeftMouseButton( e ) )
                {
                    if (e.getClickCount() == 2){
                        LogInfo logInfo = ((LogFilterTableModel)getModel()).getRow(row);
                        logInfo.m_bMarked = !logInfo.m_bMarked;
                        m_LogFilterMain.bookmarkItem(row, Integer.parseInt(logInfo.m_strLine) - 1, logInfo.m_bMarked);
                     }
                    else if(m_bAltPressed)
                    {
                        int colum = columnAtPoint(p);
                        if(colum == LogFilterTableModel.COMUMN_TAG)
                        {
                            LogInfo logInfo = ((LogFilterTableModel)getModel()).getRow(row);
                            if(m_strTagShow.contains("|" + (String)logInfo.getData(colum)))
                                m_strTagShow = m_strTagShow.replace("|" + (String)logInfo.getData(colum), "");
                            else if(m_strTagShow.contains((String)logInfo.getData(colum)))
                                m_strTagShow = m_strTagShow.replace((String)logInfo.getData(colum), "");
                            else
                                m_strTagShow += "|" + (String)logInfo.getData(colum);
                            m_LogFilterMain.notiEvent(new INotiEvent.EventParam(INotiEvent.EVENT_CHANGE_FILTER_SHOW_TAG));
                        }
                    }
                }
                else if ( SwingUtilities.isRightMouseButton( e ))
                {
                    int colum = columnAtPoint(p);
                    T.d("m_bAltPressed = " + m_bAltPressed);
                    if(m_bAltPressed)
                    {
                        if(colum == LogFilterTableModel.COMUMN_TAG)
                        {
                            T.d();
                            LogInfo logInfo = ((LogFilterTableModel)getModel()).getRow(row);
                            m_strTagRemove += "|" + (String)logInfo.getData(colum);
                            m_LogFilterMain.notiEvent(new INotiEvent.EventParam(INotiEvent.EVENT_CHANGE_FILTER_REMOVE_TAG));
                        }
                    }
                    else
                    {
                        T.d();
                        LogInfo logInfo = ((LogFilterTableModel)getModel()).getRow(row);
                        StringSelection data = new StringSelection((String)logInfo.getData(colum));
                        getToolkit();
                        Clipboard clipboard = Toolkit.getDefaultToolkit().getSystemClipboard();
                        clipboard.setContents(data, data);
                    }
                }
            }
        });
        getTableHeader().addMouseListener(new ColumnHeaderListener());
    }

    public boolean isCellEditable(int row, int column)
    {
        if(column == LogFilterTableModel.COMUMN_BOOKMARK)
            return true;
        return false;
    }

    boolean isInnerRect(Rectangle parent, Rectangle child)
    {
        if(parent.y <= child.y && (parent.y + parent.height) >= (child.y + child.height))
            return true;
        else
            return false;
    }

    String GetFilterFind()
    {
        return m_strFilterFind;
    }

    String GetFilterRemove()
    {
        return m_strFilterRemove;
    }

    String GetFilterShowPid()
    {
        return m_strPidShow;
    }

    String GetFilterShowTid()
    {
        return m_strTidShow;
    }

    String GetFilterShowTag()
    {
        return m_strTagShow;
    }

    String GetHighlight()
    {
        return m_strHighlight;
    }

    String GetAdbPath()
    {
        return m_strAdbPath;
    }

    String GetFilterRemoveTag()
    {
        return m_strTagRemove;
    }

    void gotoNextBookmark()
    {
        int nSeletectRow = getSelectedRow();
        Rectangle parent = getVisibleRect();

        LogInfo logInfo;
        for(int nIndex = nSeletectRow + 1; nIndex < getRowCount(); nIndex++)
        {
            logInfo = ((LogFilterTableModel)getModel()).getRow(nIndex);
            if(logInfo.m_bMarked)
            {
                changeSelection(nIndex, 0, false, false);
                int nVisible = nIndex;
                if(!isInnerRect(parent, getCellRect(nIndex, 0, true)))
                    nVisible = nIndex + getVisibleRowCount() / 2;
                showRow(nVisible);
                return;
            }
        }

        for(int nIndex = 0; nIndex < nSeletectRow; nIndex++)
        {
            logInfo = ((LogFilterTableModel)getModel()).getRow(nIndex);
            if(logInfo.m_bMarked)
            {
                changeSelection(nIndex, 0, false, false);
                int nVisible = nIndex;
                if(!isInnerRect(parent, getCellRect(nIndex, 0, true)))
                    nVisible = nIndex - getVisibleRowCount() / 2;
                showRow(nVisible);
                return;
            }
        }
    }

    int getVisibleRowCount()
    {
        return getVisibleRect().height/getRowHeight();
    }

    void gotoPreBookmark()
    {
        int nSeletectRow = getSelectedRow();
        Rectangle parent = getVisibleRect();

        LogInfo logInfo;
        for(int nIndex = nSeletectRow - 1; nIndex >= 0; nIndex--)
        {
            logInfo = ((LogFilterTableModel)getModel()).getRow(nIndex);
            if(logInfo.m_bMarked)
            {
                changeSelection(nIndex, 0, false, false);
                int nVisible = nIndex;
                if(!isInnerRect(parent, getCellRect(nIndex, 0, true)))
                    nVisible = nIndex - getVisibleRowCount() / 2;
                showRow(nVisible);
                return;
            }
        }

        for(int nIndex = getRowCount() - 1; nIndex > nSeletectRow; nIndex--)
        {
            logInfo = ((LogFilterTableModel)getModel()).getRow(nIndex);
            if(logInfo.m_bMarked)
            {
                changeSelection(nIndex, 0, false, false);
                int nVisible = nIndex;
                if(!isInnerRect(parent, getCellRect(nIndex, 0, true)))
                    nVisible = nIndex + getVisibleRowCount() / 2;
                showRow(nVisible);
                return;
            }
        }
    }

    public void hideColumn(int nColumn)
    {
        getColumnModel().getColumn(nColumn).setWidth(0);
        getColumnModel().getColumn(nColumn).setMinWidth(0);
        getColumnModel().getColumn(nColumn).setMaxWidth(0);
        getColumnModel().getColumn(nColumn).setPreferredWidth(0);
        getColumnModel().getColumn(nColumn).setResizable(false);
    }

    protected boolean processKeyBinding(KeyStroke ks, KeyEvent e, int condition, boolean pressed)
    {
        m_bAltPressed = e.isAltDown();
//        if(e.getID() == KeyEvent.KEY_RELEASED)
        {
            switch(e.getKeyCode())
            {
                case KeyEvent.VK_END:
                    changeSelection(getRowCount() - 1, 0, false, false);
                    return true;
                case KeyEvent.VK_HOME:
                    changeSelection(0, 0, false, false);
                    return true;
                case KeyEvent.VK_F2:
                    if(e.isControlDown() && e.getID() == KeyEvent.KEY_PRESSED)
                    {
                        int[] arSelectedRow = getSelectedRows();
                        for(int nIndex : arSelectedRow)
                        {
                            LogInfo logInfo = ((LogFilterTableModel)getModel()).getRow(nIndex);
                            logInfo.m_bMarked = !logInfo.m_bMarked;
                            m_LogFilterMain.bookmarkItem(nIndex, Integer.parseInt(logInfo.m_strLine) - 1, logInfo.m_bMarked);
                        }
                        repaint();
                    }
                    else if(!e.isControlDown() && e.getID() == KeyEvent.KEY_PRESSED)
                        gotoPreBookmark();
                    return true;
                case KeyEvent.VK_F3:
                    if(e.getID() == KeyEvent.KEY_PRESSED)
                        gotoNextBookmark();
                    return true;
                case KeyEvent.VK_F:
                    if(e.getID() == KeyEvent.KEY_PRESSED && ( (e.getModifiers() & InputEvent.CTRL_MASK) == InputEvent.CTRL_MASK))
                    {
                        m_LogFilterMain.setFindFocus();
                        return true;
                    }
                    break;
//                case KeyEvent.VK_O:
//                    if(e.getID() == KeyEvent.KEY_RELEASED)
//                    {
//                        m_LogFilterMain.openFileBrowser();
//                        return true;
//                    }
            }
        }
        return super.processKeyBinding(ks, e, condition, pressed);
    }

    public void packColumn(int vColIndex, int margin) {
        DefaultTableColumnModel colModel = (DefaultTableColumnModel)getColumnModel();
        TableColumn col = colModel.getColumn(vColIndex);
        int width = 0;

        // Get width of column header
        TableCellRenderer renderer = col.getHeaderRenderer();
        if (renderer == null) {
            renderer = getTableHeader().getDefaultRenderer();
        }
        Component comp;
//        Component comp = renderer.getTableCellRendererComponent(
//            this, col.getHeaderValue(), false, false, 0, 0);
//        width = comp.getPreferredSize().width;

        JViewport viewport = (JViewport)m_LogFilterMain.m_scrollVBar.getViewport();
        Rectangle viewRect = viewport.getViewRect();
        int nFirst = m_LogFilterMain.m_tbLogTable.rowAtPoint(new Point(0, viewRect.y));
        int nLast = m_LogFilterMain.m_tbLogTable.rowAtPoint(new Point(0, viewRect.height - 1));

        if(nLast < 0)
            nLast = m_LogFilterMain.m_tbLogTable.getRowCount();
        // Get maximum width of column data
        for (int r=nFirst; r<nFirst + nLast; r++) {
            renderer = getCellRenderer(r, vColIndex);
            comp = renderer.getTableCellRendererComponent(
                this, getValueAt(r, vColIndex), false, false, r, vColIndex);
            width = Math.max(width, comp.getPreferredSize().width);
        }

        // Add margin
        width += 2*margin;

        // Set the width
        col.setPreferredWidth(width);
    }

    public float getFontSize()
    {
        return m_fFontSize;
    }
    
    public int getColumnWidth(int nColumn)
    {
        return getColumnModel().getColumn(nColumn).getWidth();
    }

    public void showColumn(int nColumn, boolean bShow)
    {
        m_arbShow[nColumn] = bShow;
        if(bShow)
        {
            getColumnModel().getColumn(nColumn).setResizable(true);
            getColumnModel().getColumn(nColumn).setMaxWidth(LogFilterTableModel.ColWidth[nColumn] * 1000);
            getColumnModel().getColumn(nColumn).setMinWidth(1);
            getColumnModel().getColumn(nColumn).setWidth(LogFilterTableModel.ColWidth[nColumn]);
            getColumnModel().getColumn(nColumn).setPreferredWidth(LogFilterTableModel.ColWidth[nColumn]);
        }
        else
            hideColumn(nColumn);
    }

    public void setColumnWidth()
    {
        for(int iIndex = 0; iIndex < getColumnCount(); iIndex++)
        {
            showColumn(iIndex, true);
        }
        showColumn(LogFilterTableModel.COMUMN_BOOKMARK, false);
//        showColumn(LogFilterTableModel.COMUMN_THREAD, false);
    }

    void setFilterFind(String strFind)
    {
        m_strFilterFind = strFind;
    }

    void SetFilterRemove(String strRemove)
    {
        m_strFilterRemove = strRemove;
    }

    void SetFilterShowTag(String strShowTag)
    {
        m_strTagShow = strShowTag;
    }

    void SetFilterShowPid(String strShowPid)
    {
        m_strPidShow = strShowPid;
    }

    void SetFilterShowTid(String strShowTid)
    {
        m_strTidShow = strShowTid;
    }

    void SetHighlight(String strHighlight)
    {
        m_strHighlight = strHighlight;
    }

    void SetAdbPath(String strAdbPath)
    {
        m_strAdbPath = strAdbPath;
    }

    void SetFilterRemoveTag(String strRemoveTag)
    {
        m_strTagRemove = strRemoveTag;
    }

    public void setFontSize(int nFontSize)
    {
        m_fFontSize = nFontSize;
        setRowHeight(nFontSize + 8);
    }

    public void setLogParser(ILogParser iLogParser)
    {
        m_iLogParser = iLogParser;
    }

    public void setValueAt(Object aValue, int row, int column)
    {
        LogInfo logInfo = ((LogFilterTableModel)getModel()).getRow(row);
        if(column == LogFilterTableModel.COMUMN_BOOKMARK)
        {
            logInfo.m_strBookmark = (String)aValue;
            m_LogFilterMain.setBookmark(Integer.parseInt(logInfo.m_strLine) - 1, (String)aValue);
        }
    }

    public class LogCellRenderer extends DefaultTableCellRenderer
    {
        private static final long serialVersionUID = 1L;
        boolean m_bChanged;

        public Component getTableCellRendererComponent(JTable table,
                                                       Object value,
                                                       boolean isSelected,
                                                       boolean hasFocus,
                                                       int row,
                                                       int column)
        {
            if(value != null)
                value = remakeData(column, (String)value);
            Component c = super.getTableCellRendererComponent(table,
                                                              value,
                                                              isSelected,
                                                              hasFocus,
                                                              row,
                                                              column);
            LogInfo logInfo = ((LogFilterTableModel)getModel()).getRow(row);
            c.setFont(getFont().deriveFont(m_fFontSize));
            c.setForeground(logInfo.m_TextColor);
            if(isSelected)
            {
                if(logInfo.m_bMarked)
                    c.setBackground(new Color(LogColor.COLOR_BOOKMARK2));
                else
                    c.setBackground(FlatUI.SELECT);   // 포커스가 없어도 같은 선택색을 쓴다.
            }
            else if(logInfo.m_bMarked)
                c.setBackground(new Color(LogColor.COLOR_BOOKMARK));
            else
                c.setBackground((row % 2 == 0) ? Color.WHITE : FlatUI.BG_SOFT);
            ((JComponent) c).setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 7, 0, 4));
            // 표시(북마크)한 줄은 줄 번호 앞에 빨간 점을 찍는다.
            if(c instanceof javax.swing.JLabel)
                ((javax.swing.JLabel) c).setIcon(column == LogFilterTableModel.COMUMN_LINE ? (logInfo.m_bMarked ? FlatUI.DOT_MARK : FlatUI.DOT_BLANK) : null);
            
            String message = logInfo.m_strMessage;
            FontMetrics fontMetrics = c.getFontMetrics(c.getFont());
            int stringWidth = fontMetrics.stringWidth(message);
            int visibleColumnWidth = getVisibleColumnWidth(table, column);            
            if (column == LogFilterTableModel.COMUMN_MESSAGE && stringWidth > visibleColumnWidth) {
                ((JComponent) c).setToolTipText("<html><p width=\"" + visibleColumnWidth + "\">" + convertToHtml(logInfo.m_strMessage) + "</p></html>");
                ToolTipManager.sharedInstance().setDismissDelay(Integer.MAX_VALUE);                
            } else {
                ((JComponent) c).setToolTipText(null);
            }
            
            return c;
        }
        
        private int getVisibleColumnWidth(JTable table, int column) {
            Rectangle cellRect = table.getCellRect(0, column, true);
            return cellRect.width;
        }        

        String remakeData(int nIndex, String strText)
        {
            if(nIndex != LogFilterTableModel.COMUMN_MESSAGE && nIndex != LogFilterTableModel.COMUMN_TAG) return strText;

            String strFind = nIndex == LogFilterTableModel.COMUMN_MESSAGE ? GetFilterFind() : GetFilterShowTag();
            m_bChanged = false;

            strText = strText.replace( " ", "\u00A0" );

            // 글자별 스타일을 먼저 계산한 뒤 HTML 을 한 번에 만든다.
            //  - 원문의 <, >, & 가 태그로 해석되지 않도록 escape 한다. (iOS 의 <private> 등)
            //  - Highlight 와 Find 가 서로의 태그를 깨뜨리지 않는다.
            //  - 대소문자 구분 없이 모든 위치에 적용한다.
            int[] arBack = new int[strText.length()];      // 0: 없음, n: Highlight 색상 index + 1
            boolean[] arFind = new boolean[strText.length()];

            String[] arColor = (LogColor.COLOR_HIGHLIGHT != null && LogColor.COLOR_HIGHLIGHT.length > 0)
                    ? LogColor.COLOR_HIGHLIGHT : new String[] { "00FF00" };

            markFind(strText, GetHighlight(), "|", arBack, null, arColor.length);
            markFind(strText, strFind, "|&", null, arFind, 0);   // 필터(Find/Tag)는 '&'(AND) 도 구분자로 사용

            if(m_bChanged)
            {
                StringBuilder sb = new StringBuilder(strText.length() + 64);
                sb.append("<html><nobr>");

                int nStart = 0;
                while(nStart < strText.length())
                {
                    int nEnd = nStart + 1;
                    while(nEnd < strText.length() && arBack[nEnd] == arBack[nStart] && arFind[nEnd] == arFind[nStart])
                        nEnd++;

                    boolean bBack = arBack[nStart] > 0;
                    boolean bFind = arFind[nStart];

                    if(bBack) sb.append("<span style=\"background-color:#").append(toHtmlColor(arColor[arBack[nStart] - 1])).append("\">");
                    if(bFind) sb.append("<font color=#FF0000>");
                    if(bBack || bFind) sb.append("<b>");
                    sb.append(convertToHtml(strText.substring(nStart, nEnd)));
                    if(bBack || bFind) sb.append("</b>");
                    if(bFind) sb.append("</font>");
                    if(bBack) sb.append("</span>");

                    nStart = nEnd;
                }

                sb.append("</nobr></html>");
                strText = sb.toString();
            }

            return strText.replace("\t", "    ");
        }

        // strFind 의 각 단어가 나타나는 모든 위치를 표시한다. (대소문자 구분 없음)
        void markFind(String strText, String strFind, String strDelim, int[] arBack, boolean[] arFind, int nColorCount)
        {
            if(strFind == null || strFind.length() <= 0) return;

            String strLower = strText.toLowerCase();
            // toLowerCase 로 길이가 달라지는 드문 문자가 있으면 위치가 어긋나므로 원문 기준으로 찾는다.
            boolean bSameLength = strLower.length() == strText.length();

            StringTokenizer stk = new StringTokenizer(strFind.replace( " ", "\u00A0" ), strDelim);
            int nToken = 0;

            while(stk.hasMoreElements())
            {
                String strToken = stk.nextToken();
                String strSource = bSameLength ? strLower : strText;
                String strKey = bSameLength ? strToken.toLowerCase() : strToken;
                if(strKey.length() != strToken.length()) { strSource = strText; strKey = strToken; }

                int nFrom = 0;
                int nPos;
                while(strKey.length() > 0 && (nPos = strSource.indexOf(strKey, nFrom)) >= 0)
                {
                    for(int i = nPos; i < nPos + strKey.length(); i++)
                    {
                        if(arBack != null) arBack[i] = (nToken % nColorCount) + 1;
                        if(arFind != null) arFind[i] = true;
                    }
                    m_bChanged = true;
                    nFrom = nPos + strKey.length();
                }
                nToken++;
            }
        }

        // "FFFF" 처럼 6자리가 아닌 색상 값은 Java 버전에 따라 다르게 해석되므로 6자리로 맞춘다.
        String toHtmlColor(String strColor)
        {
            strColor = strColor.replace("#", "").replace("0x", "");
            while(strColor.length() < 6)
                strColor = "0" + strColor;
            return strColor;
        }
    }

    public static String convertToHtml(String input) {
        String output = input;
        output = output.replaceAll("&", "&amp;");
        output = output.replaceAll("<", "&lt;");
        output = output.replaceAll(">", "&gt;");
        output = output.replaceAll("\"", "&quot;");
        output = output.replaceAll("'", "&#39;");
        return output;
    }

    public void showRow(int row)
    {
        if(row < 0 ) row = 0;
        if(row > getRowCount() - 1) row = getRowCount() - 1;

        Rectangle rList = getVisibleRect();
        Rectangle rCell = getCellRect(row, 0, true);
        if(rList != null && rCell != null)
        {
            Rectangle scrollToRect = new Rectangle((int)rList.getX(), (int)rCell.getY(), (int)(rList.getWidth()), (int)rCell.getHeight());
            scrollRectToVisible(scrollToRect);
        }
    }

    public void showRow(int row, boolean bCenter)
    {
        int nLastSelectedIndex = getSelectedRow();

        changeSelection(row, 0, false, false);
        int nVisible = row;
        if(nLastSelectedIndex <= row || nLastSelectedIndex == -1)
            nVisible = row + getVisibleRowCount() / 2;
        else
            nVisible = row - getVisibleRowCount() / 2;
        if(nVisible < 0) nVisible = 0;
        else if(nVisible > getRowCount() - 1) nVisible = getRowCount() - 1;
        showRow(nVisible);
    }

    public class ColumnHeaderListener extends MouseAdapter {
        public void mouseClicked(MouseEvent evt) {

            if ( SwingUtilities.isLeftMouseButton( evt ) && evt.getClickCount() == 2 )
            {
                JTable table = ((JTableHeader)evt.getSource()).getTable();
                TableColumnModel colModel = table.getColumnModel();

                // The index of the column whose header was clicked
                int vColIndex = colModel.getColumnIndexAtX(evt.getX());

                if (vColIndex == -1) {
                    T.d("vColIndex == -1");
                    return;
                }
                packColumn(vColIndex, 1);
            }
        }
    }

    @Override
    public void focusGained( FocusEvent arg0 )
    {
    }

    @Override
    public void focusLost( FocusEvent arg0 )
    {
        m_bAltPressed = false;
    }

    @Override
    public void actionPerformed( ActionEvent arg0 )
    {
        Clipboard system = Toolkit.getDefaultToolkit().getSystemClipboard();;
        StringBuffer sbf = new StringBuffer();
        int numrows = getSelectedRowCount();
        int[] rowsselected = getSelectedRows();
//        if ( !( ( numrows - 1 == rowsselected[rowsselected.length - 1] - rowsselected[0] && numrows == rowsselected.length )
//                && ( numcols - 1 == colsselected[colsselected.length - 1] - colsselected[0] && numcols == colsselected.length ) ) )
//        {
//            JOptionPane.showMessageDialog( null, "Invalid Copy Selection", "Invalid Copy Selection", JOptionPane.ERROR_MESSAGE );
//            return;
//        }

        for ( int i = 0; i < numrows; i++ )
        {
            for ( int j = 0; j < m_arbShow.length; j++ )
            {
                if(!(j == LogFilterTableModel.COMUMN_LINE) && m_arbShow[j])
                {
                    StringBuffer strTemp = new StringBuffer((String)getValueAt( rowsselected[i], j ));
                    if(j == LogFilterTableModel.COMUMN_TAG)
                    {
                        String strTag = strTemp.toString();
                        for(int k = 0; k < m_nTagLength - strTag.length(); k++)
                            strTemp.append(" ");
                    }
                    else if(j == LogFilterTableModel.COMUMN_THREAD || j == LogFilterTableModel.COMUMN_PID)
                    {
                        String strTag = strTemp.toString();
                        for(int k = 0; k < 8 - strTag.length(); k++)
                            strTemp.append(" ");
                    }
                    strTemp.append(" ");
                    sbf.append( strTemp );
                }
            }
            sbf.append( "\n" );
        }
        StringSelection stsel = new StringSelection( sbf.toString() );
        system = Toolkit.getDefaultToolkit().getSystemClipboard();
        system.setContents(stsel,stsel);
    }
    
    public void setTagLength(int nLength)
    {
        if(m_nTagLength < nLength)
        {
            m_nTagLength = nLength;
            T.d("m_nTagLength = " + m_nTagLength);
        }
    }
}
