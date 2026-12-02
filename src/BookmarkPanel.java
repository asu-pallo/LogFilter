import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.Collections;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListCellRenderer;
import javax.swing.ListSelectionModel;

/**
 * 더블클릭(또는 Ctrl+F2)으로 표시한 줄의 목록.
 * 항목을 누르면 그 줄로 이동하고, 오른쪽 x 를 누르면 표시를 해제한다.
 */
public class BookmarkPanel extends JPanel
{
    private static final long serialVersionUID = 1L;

    static final int   PANEL_WIDTH  = 270;
    static final int   CELL_HEIGHT  = 46;
    static final int   CLOSE_WIDTH  = 28;
    static final Color COLOR_LINE_NO = new Color(0x1D5FD0);

    final LogFilterMain    m_main;
    final DefaultListModel m_model = new DefaultListModel();
    final JList            m_list;
    ArrayList<Integer>     m_arLastLine = new ArrayList<Integer>();
    int                    m_nHover = -1;
    boolean                m_bHoverClose;

    public BookmarkPanel(LogFilterMain main)
    {
        super(new BorderLayout());
        m_main = main;
        setBackground(FlatUI.BG);
        setBorder(BorderFactory.createMatteBorder(0, 1, 0, 0, FlatUI.LINE));
        setPreferredSize(new Dimension(PANEL_WIDTH, 100));

        // 머리글 : 제목 + 이전 / 다음 / 모두 지우기
        JLabel title = new JLabel("Bookmarks");
        title.setFont(FlatUI.uiFont(Font.BOLD, 13f));
        title.setForeground(FlatUI.TEXT);

        JButton btnPrev = iconButton(FlatUI.ICON_UP, "Previous bookmark (F2)");
        JButton btnNext = iconButton(FlatUI.ICON_DOWN, "Next bookmark (F3)");
        JButton btnClear = iconButton(FlatUI.ICON_TRASH, "Remove all bookmarks");
        btnPrev.addActionListener(new ActionListener()
        {
            public void actionPerformed(ActionEvent e)
            {
                m_main.m_tbLogTable.gotoPreBookmark();
            }
        });
        btnNext.addActionListener(new ActionListener()
        {
            public void actionPerformed(ActionEvent e)
            {
                m_main.m_tbLogTable.gotoNextBookmark();
            }
        });
        btnClear.addActionListener(new ActionListener()
        {
            public void actionPerformed(ActionEvent e)
            {
                m_main.clearBookmarks();
                refresh();
            }
        });

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        buttons.setOpaque(false);
        buttons.add(btnPrev);
        buttons.add(btnNext);
        buttons.add(btnClear);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(FlatUI.BG);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, FlatUI.LINE),
                BorderFactory.createEmptyBorder(6, 12, 6, 6)));
        header.add(title, BorderLayout.WEST);
        header.add(buttons, BorderLayout.EAST);

        m_list = new JList(m_model)
        {
            private static final long serialVersionUID = 1L;

            protected void paintComponent(Graphics g0)
            {
                super.paintComponent(g0);
                if(getModel().getSize() > 0) return;

                // 비어 있을 때 안내
                Graphics2D g = (Graphics2D)g0.create();
                FlatUI.quality(g);
                g.setFont(FlatUI.uiFont(Font.PLAIN, 12.5f));
                g.setColor(FlatUI.TEXT_SUB);
                g.drawString("No bookmarks yet.", 14, 28);
                g.setColor(FlatUI.TEXT_OFF);
                g.drawString("Double-click a line to add one.", 14, 46);
                g.dispose();
            }
        };
        m_list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        m_list.setFixedCellHeight(CELL_HEIGHT);
        m_list.setBackground(FlatUI.BG);
        m_list.setCellRenderer(new ItemRenderer());
        m_list.setFocusable(false);

        MouseAdapter mouse = new MouseAdapter()
        {
            public void mousePressed(MouseEvent e)
            {
                int nIndex = indexAt(e);
                if(nIndex < 0) return;

                LogInfo logInfo = (LogInfo)m_model.get(nIndex);
                int nLine = Integer.parseInt(logInfo.m_strLine) - 1;
                if(e.getX() >= m_list.getWidth() - CLOSE_WIDTH)
                {
                    m_main.removeBookmark(nLine);
                    refresh();
                }
                else
                {
                    m_list.setSelectedIndex(nIndex);
                    m_main.jumpToLine(nLine);
                }
            }

            public void mouseMoved(MouseEvent e)
            {
                setHover(indexAt(e), e.getX() >= m_list.getWidth() - CLOSE_WIDTH);
            }

            public void mouseExited(MouseEvent e)
            {
                setHover(-1, false);
            }
        };
        m_list.addMouseListener(mouse);
        m_list.addMouseMotionListener(mouse);

        JScrollPane scroll = new JScrollPane(m_list);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(FlatUI.BG);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        add(header, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
    }

    JButton iconButton(int nIcon, String strToolTip)
    {
        JButton button = new JButton();
        FlatUI.button(button, false, nIcon, FlatUI.ICON_NONE);
        button.setToolTipText(strToolTip);
        button.setPreferredSize(new Dimension(30, 26));
        return button;
    }

    int indexAt(MouseEvent e)
    {
        int nIndex = m_list.locationToIndex(e.getPoint());
        if(nIndex < 0) return -1;
        Rectangle bounds = m_list.getCellBounds(nIndex, nIndex);
        return (bounds != null && bounds.contains(e.getPoint())) ? nIndex : -1;
    }

    void setHover(int nIndex, boolean bClose)
    {
        if(m_nHover == nIndex && m_bHoverClose == bClose) return;
        m_nHover = nIndex;
        m_bHoverClose = bClose;
        m_list.repaint();
    }

    public int getBookmarkCount()
    {
        return m_arLastLine.size();
    }

    /** 표시된 줄이 바뀌었으면 목록을 다시 만든다. (주기적으로 호출된다) */
    public void refresh()
    {
        ArrayList<Integer> arLine;
        try
        {
            arLine = new ArrayList<Integer>(m_main.m_hmBookmarkAll.keySet());
        }
        catch(Exception e)
        {
            return;   // 다른 스레드에서 변경 중이면 다음 주기에 다시 시도한다.
        }
        Collections.sort(arLine);
        if(arLine.equals(m_arLastLine)) return;

        Object selected = m_list.getSelectedValue();
        m_model.clear();
        ArrayList<Integer> arValid = new ArrayList<Integer>();
        for(int i = 0; i < arLine.size(); i++)
        {
            int nLine = arLine.get(i).intValue();
            if(nLine < 0 || nLine >= m_main.m_arLogInfoAll.size()) continue;
            m_model.addElement(m_main.m_arLogInfoAll.get(nLine));
            arValid.add(arLine.get(i));
        }
        m_arLastLine = arValid;
        if(selected != null)
            m_list.setSelectedValue(selected, false);
    }

    // 한 항목 : [줄 번호] 메시지 / 시간 · 태그   [x]
    class ItemRenderer extends JComponent implements ListCellRenderer
    {
        private static final long serialVersionUID = 1L;
        LogInfo m_logInfo;
        boolean m_bSelected;
        int     m_nIndex;

        public Component getListCellRendererComponent(JList list, Object value, int index, boolean isSelected, boolean cellHasFocus)
        {
            m_logInfo = (LogInfo)value;
            m_bSelected = isSelected;
            m_nIndex = index;
            return this;
        }

        String clip(String strText, FontMetrics fm, int nWidth)
        {
            if(fm.stringWidth(strText) <= nWidth) return strText;
            int nEnd = strText.length();
            while(nEnd > 0 && fm.stringWidth(strText.substring(0, nEnd) + "…") > nWidth)
                nEnd--;
            return strText.substring(0, nEnd) + "…";
        }

        protected void paintComponent(Graphics g0)
        {
            Graphics2D g = (Graphics2D)g0.create();
            FlatUI.quality(g);
            int w = getWidth(), h = getHeight();

            g.setColor(m_bSelected ? FlatUI.SELECT : (m_nIndex == m_nHover ? FlatUI.HOVER : FlatUI.BG));
            g.fillRect(0, 0, w, h);
            g.setColor(FlatUI.LINE);
            g.drawLine(0, h - 1, w, h - 1);

            Font mono = new Font(FlatUI.monoFamily(), Font.PLAIN, 11);
            g.setFont(mono);
            FontMetrics fm = g.getFontMetrics();
            int nLineWidth = Math.max(40, fm.stringWidth(m_logInfo.m_strLine) + 10);
            int nTextX = 12 + nLineWidth;
            int nTextWidth = w - nTextX - CLOSE_WIDTH;

            g.setColor(COLOR_LINE_NO);
            g.drawString(m_logInfo.m_strLine, 12, 19);

            g.setColor(FlatUI.TEXT);
            g.drawString(clip(m_logInfo.m_strMessage == null ? "" : m_logInfo.m_strMessage.trim(), fm, nTextWidth), nTextX, 19);

            String strSub = (m_logInfo.m_strTime == null ? "" : m_logInfo.m_strTime.trim());
            if(m_logInfo.m_strTag != null && m_logInfo.m_strTag.trim().length() > 0)
                strSub += (strSub.length() > 0 ? " · " : "") + m_logInfo.m_strTag.trim();
            g.setFont(FlatUI.uiFont(Font.PLAIN, 11f));
            g.setColor(FlatUI.TEXT_SUB);
            g.drawString(clip(strSub, g.getFontMetrics(), nTextWidth), nTextX, 36);

            boolean bCloseHover = (m_nIndex == m_nHover && m_bHoverClose);
            FlatUI.paintIcon(g, FlatUI.ICON_CLOSE, w - CLOSE_WIDTH + 5, (h - FlatUI.ICON_SIZE) / 2, bCloseHover ? FlatUI.TEXT : FlatUI.TEXT_OFF);
            g.dispose();
        }
    }
}
