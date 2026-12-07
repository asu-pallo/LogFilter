import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Container;
import java.awt.Desktop;
import java.awt.Dimension;
import java.awt.EventQueue;
import java.awt.FileDialog;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.awt.GridLayout;
import java.awt.HeadlessException;
import java.awt.Insets;
import java.awt.Toolkit;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.StringSelection;
import java.awt.datatransfer.Transferable;
import java.awt.dnd.DnDConstants;
import java.awt.dnd.DropTarget;
import java.awt.dnd.DropTargetDragEvent;
import java.awt.dnd.DropTargetDropEvent;
import java.awt.dnd.DropTargetEvent;
import java.awt.dnd.DropTargetListener;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.InputEvent;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.DataInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Properties;
import java.util.StringTokenizer;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.JToggleButton;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.event.CaretEvent;
import javax.swing.event.CaretListener;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;

public class LogFilterMain extends JFrame implements INotiEvent
{
    private static final long serialVersionUID           = 1L;
    
    static final String       LOGFILTER                  = "LogFilter";
    static final String       VERSION                    = "Version 3.0.1";
    static final String       MODIFIER                  = "(Modifier: Asukim)";
    static final String       MODIFIER_PREV             = "(Modifier: KimMinTae)";   // 2.3.17 까지의 변경 이력에 쓰는 표기
    final String              COMBO_ANDROID              = "Android          ";
    final String              COMBO_IOS                  = "ios";
    final String              COMBO_CUSTOM_COMMAND       = "custom command";
    final String              IOS_DEFAULT_CMD            = "adb logcat -v time ";
    final String              IOS_SELECTED_CMD_FIRST     = "adb -s ";
    final String              IOS_SELECTED_CMD_LAST      = " logcat -v time ";
//    final String              ANDROID_DEFAULT_CMD        = "logcat -v time ";
//    final String              ANDROID_THREAD_CMD         = "logcat -v threadtime ";
//    final String              ANDROID_EVENT_CMD          = "logcat -b events -v time ";
//    final String              ANDROID_RADIO_CMD          = "logcat -b radio -v time          ";
//    final String              ANDROID_CUSTOM_CMD         = "logcat ";
    final String              ANDROID_DEFAULT_CMD_FIRST  = "adb ";
    final String              ANDROID_SELECTED_CMD_FIRST = "adb -s ";
//    final String              ANDROID_SELECTED_CMD_LAST  = " logcat -v time ";
    final String[]            DEVICES_CMD                = {"adb devices", "idevice_id", ""};
    
    static final int          DEFAULT_WIDTH              = 1200;
    static final int          DEFAULT_HEIGHT             = 720;
    static final int          MIN_WIDTH                  = 1100;
    static final int          MIN_HEIGHT                 = 500;
    
    static final int          DEVICES_ANDROID            = 0;
    static final int          DEVICES_IOS                = 1;
    static final int          DEVICES_CUSTOM             = 2;
    
    static final int          STATUS_CHANGE              = 1;
    static final int          STATUS_PARSING             = 2;
    static final int          STATUS_READY               = 4;
    
    final int                 L                          = SwingConstants.LEFT;
    final int                 C                          = SwingConstants.CENTER;
    final int                 R                          = SwingConstants.RIGHT;
    
    JTabbedPane               m_tpTab;
    JTextField                m_tfStatus;
    IndicatorPanel            m_ipIndicator;
    ArrayList<TagInfo>        m_arTagInfo;
    ArrayList<LogInfo>        m_arLogInfoAll;
    ArrayList<LogInfo>        m_arLogInfoFiltered;
    HashMap<Integer, Integer> m_hmBookmarkAll;
    HashMap<Integer, Integer> m_hmBookmarkFiltered;
    HashMap<Integer, Integer> m_hmErrorAll;
    HashMap<Integer, Integer> m_hmErrorFiltered;
    ILogParser                m_iLogParser;
    LogTable                  m_tbLogTable;
//    TagTable                    m_tbTagTable;
    JScrollPane               m_scrollVBar;
//    JScrollPane                 m_scrollVTagBar;
    LogFilterTableModel       m_tmLogTableModel;
//    TagFilterTableModel         m_tmTagTableModel;
    boolean                   m_bUserFilter;
    
    //Word Filter, tag filter
    JTextField                m_tfAdbPath;
    JTextField                m_tfHighlight;
    JTextField                m_tfFindWord;
    JTextField                m_tfRemoveWord;
    JTextField                m_tfShowTag;
    JTextField                m_tfRemoveTag;
    JTextField                m_tfShowPid;
    JTextField                m_tfShowTid;
    
    //Device
    JButton                   m_btnDevice;
    JList                     m_lDeviceList;
    JComboBox                 m_comboDeviceCmd;
    JComboBox                 m_comboCmd;
    JButton                   m_btnSetFont;

    //Log filter enable/disable
    JCheckBox                 m_chkEnableFind;
    JCheckBox                 m_chkEnableRemove;
    JCheckBox                 m_chkEnableShowTag;
    JCheckBox                 m_chkEnableRemoveTag;
    JCheckBox                 m_chkEnableShowPid;
    JCheckBox                 m_chkEnableShowTid;
    JCheckBox                 m_chkEnableHighlight;
    JCheckBox                 m_chkEnableAdbPath;

    //Log filter
    JCheckBox                 m_chkVerbose;
    JCheckBox                 m_chkDebug;
    JCheckBox                 m_chkInfo;
    JCheckBox                 m_chkWarn;
    JCheckBox                 m_chkError;
    JCheckBox                 m_chkFatal;
    
    //Show column
    JCheckBox                 m_chkClmBookmark;
    JCheckBox                 m_chkClmLine;
    JCheckBox                 m_chkClmDate;
    JCheckBox                 m_chkClmTime;
    JCheckBox                 m_chkClmLogLV;
    JCheckBox                 m_chkClmPid;
    JCheckBox                 m_chkClmThread;
    JCheckBox                 m_chkClmTag;
    JCheckBox                 m_chkClmMessage;
    
    JTextField                m_tfFontSize;
//    JTextField                  m_tfProcessCmd;
    JComboBox                 m_comboEncode;
    JComboBox                 m_jcFontType;
    JButton                   m_btnRun;
    JButton                   m_btnClear;
    JToggleButton             m_tbtnPause;
    JButton                   m_btnStop;
    
    String                    m_strLogFileName;
    String                    m_strSelectedDevice;
//    String                      m_strProcessCmd;
    Process                   m_Process;
    Thread                    m_thProcess;
    Thread                    m_thWatchFile;
    Thread                    m_thFilterParse;
    boolean                   m_bPauseADB;
    
    Object                    FILE_LOCK;
    Object                    FILTER_LOCK;
    volatile int              m_nChangedFilter;
    int                       m_nFilterLogLV;
    int                       m_nWinWidth  = DEFAULT_WIDTH;
    int                       m_nWinHeight = DEFAULT_HEIGHT;
    int                       m_nLastWidth;
    int                       m_nLastHeight;
    int                       m_nWindState;
    static RecentFileMenu     m_recentMenu;
    static int                m_nFrameCount;
//    String                    m_strLastDir;

    public static void main(final String args[]) {
    	LogFilterMain mainFrame = createFrame(args);
    	mainFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
    	mainFrame.setVisible(true);
    }
    
    private static LogFilterMain createFrame(final String args[]) {
//        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        LogFilterMain mainFrame = new LogFilterMain();
        mainFrame.setTitle(LOGFILTER + " " + VERSION + " " + MODIFIER);

        // macOS 의 Cmd+Q 는 windowClosing 을 거치지 않으므로, 종료 직전에 설정(컬럼 너비 등)을 저장한다.
        if(!s_bShutdownHookAdded)
        {
            s_bShutdownHookAdded = true;
            Runtime.getRuntime().addShutdownHook(new Thread(new Runnable()
            {
                public void run()
                {
                    mainFrame.saveSetting();
                }
            }));
        }
//        mainFrame.addWindowListener(new WindowEventHandler());

        JMenuBar menubar = new JMenuBar();
        JMenu file = new JMenu("File");
        file.setMnemonic(KeyEvent.VK_F);

        JMenuItem fileOpen = new JMenuItem("Open File...");
        fileOpen.setMnemonic(KeyEvent.VK_O);
        fileOpen.setAccelerator( KeyStroke.getKeyStroke(KeyEvent.VK_O,
                ActionEvent.ALT_MASK) );
        fileOpen.setToolTipText("Open log file");
        fileOpen.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent event) {
                mainFrame.openFileBrowser();
            }
        });
        
        m_recentMenu = new RecentFileMenu("RecentFile",10){
            public void onSelectFile(String filePath){
                mainFrame.parseFile(new File(filePath));
            }
        };
        
        JMenuItem openLogFoler = new JMenuItem("Show in Finder");
        openLogFoler.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent event) {
                Desktop desktop = Desktop.getDesktop();
                File dirToOpen = null;
                try {
                    dirToOpen = logDir();
                    desktop.open(dirToOpen);
                } catch (Exception e) {
                }
            }
        });
        
        JMenuItem newWindow = new JMenuItem("Open in New Window");
        newWindow.setMnemonic(KeyEvent.VK_N);
        newWindow.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_N, ActionEvent.ALT_MASK));
        newWindow.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent event) {
            	LogFilterMain newFrame = createFrame(args);
                newFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
                newFrame.setVisible(true);
            }
        });
        
        file.add(newWindow);
        file.add(fileOpen);
        file.add(m_recentMenu);
        file.add(openLogFoler);

        menubar.add(file);
        mainFrame.setJMenuBar(menubar);
        
        if(args != null && args.length > 0)
        {
            EventQueue.invokeLater(new Runnable()
            {
                public void run()
                {
                    mainFrame.parseFile(new File(args[0]));
                }
            });
        }
        
        // 
        m_nFrameCount += 1;
        
        return mainFrame;
    }

    String makeFilename()
    {
    	boolean isIos = (m_comboDeviceCmd != null && m_comboDeviceCmd.getSelectedIndex() == DEVICES_IOS);
        Date now = new Date();
        SimpleDateFormat format = new SimpleDateFormat("yyyyMMdd_HHmmss");
        String name = "LogFilter_" + (isIos ? "ios_" : "android_") + format.format(now) + ".txt";
        return new File(logDir(), name).getPath();
    }

    // 실행 위치(작업 폴더)와 상관없이 jar 기준으로 모은다.
    // .app 안의 jar 면 앱을 통째로 바꿔도 남도록 .app 옆 "LogFilter log/", 그 밖엔 jar 옆 log/.
    static File logDir()
    {
        File dir;
        try {
            File jar = new File(LogFilterMain.class.getProtectionDomain().getCodeSource().getLocation().toURI());
            File jarDir = jar.isFile() ? jar.getParentFile() : jar;
            File app = jarDir.getParentFile() == null ? null : jarDir.getParentFile().getParentFile();
            if (jarDir.getName().equals("Resources") && app != null && app.getName().endsWith(".app")) {
                dir = new File(app.getParentFile(), "LogFilter log");
            } else {
                dir = new File(jarDir, "log");
            }
        } catch (Exception e) {
            dir = new File("log");
        }
        dir.mkdirs();
        return dir;
    }
    
    static boolean s_bSettingSaved = false;
    static boolean s_bShutdownHookAdded = false;

    // 창 닫기 / Cmd+Q 어느 쪽으로 종료해도 한 번만 저장한다.
    synchronized void saveSetting()
    {
        if(s_bSettingSaved) return;
        s_bSettingSaved = true;

        saveFilter();
        saveColor();
    }

    void exit()
    {
        if(m_Process != null) m_Process.destroy();
        if(m_thProcess != null) m_thProcess.interrupt();
        if(m_thWatchFile != null) m_thWatchFile.interrupt();
        if(m_thFilterParse != null) m_thFilterParse.interrupt();

        saveSetting();
        System.exit(0);
    }

    /**
     * @throws HeadlessException
     */
    public LogFilterMain()
    {
        super();
        
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
            	// New Window 로 모든 Frame 이 닫히면 프로세서를 종료한다.
            	m_nFrameCount -= 1;
            	
            	if (m_nFrameCount <= 0) {
            		exit();
            	}
            }
        });
        initValue();
        createComponent();

        Container pane = getContentPane();
        pane.setLayout(new BorderLayout());

        pane.add(getOptionPanel(), BorderLayout.NORTH);
        pane.add(getBookmarkPanel(), BorderLayout.WEST);
        pane.add(getStatusPanel(), BorderLayout.SOUTH);
        pane.add(getTabPanel(), BorderLayout.CENTER);
        m_bookmarkPanel = new BookmarkPanel(this);
        m_bookmarkPanel.setVisible(false);
        pane.add(m_bookmarkPanel, BorderLayout.EAST);

        setDnDListener();
        addChangeListener();
        startFilterParse();

        setVisible(true);
        addDesc();
        loadFilter();
        loadColor();
        loadCmd();
        m_tbLogTable.setColumnWidth();
        loadOption();

//        if(m_nWindState == JFrame.MAXIMIZED_BOTH)
//        else
            setSize(m_nWinWidth, m_nWinHeight);
            setExtendedState( m_nWindState );
        setMinimumSize(new Dimension(MIN_WIDTH, MIN_HEIGHT));
    }
    
    final String INI_FILE           = "LogFilter.ini";
    final String INI_FILE_CMD       = "LogFilterCmd.ini";
    final String INI_FILE_COLOR     = "LogFilterColor.ini";
    final String INI_LAST_DIR       = "LAST_DIR";
    final String INI_CMD_COUNT      = "CMD_COUNT";
    final String INI_CMD            = "CMD_";
    final String INI_FONT_TYPE      = "FONT_TYPE";
    final String INI_WORD_FIND      = "WORD_FIND";
    final String INI_WORD_REMOVE    = "WORD_REMOVE";
    final String INI_TAG_SHOW       = "TAG_SHOW";
    final String INI_TAG_REMOVE     = "TAG_REMOVE";
    final String INI_HIGHLIGHT      = "HIGHLIGHT";
    final String INI_ADBPATH        = "ADBPATH";
    final String INI_PID_SHOW       = "PID_SHOW";
    final String INI_TID_SHOW       = "TID_SHOW";
    final String INI_COLOR_0        = "INI_COLOR_0";
    final String INI_COLOR_1        = "INI_COLOR_1";
    final String INI_COLOR_2        = "INI_COLOR_2";
    final String INI_COLOR_3        = "INI_COLOR_3(E)";
    final String INI_COLOR_4        = "INI_COLOR_4(W)";
    final String INI_COLOR_5        = "INI_COLOR_5";
    final String INI_COLOR_6        = "INI_COLOR_6(I)";
    final String INI_COLOR_7        = "INI_COLOR_7(D)";
    final String INI_COLOR_8        = "INI_COLOR_8(F)";
    final String INI_HIGILIGHT_COUNT= "INI_HIGILIGHT_COUNT";
    final String INI_HIGILIGHT_=    "INI_HIGILIGHT_";
    final String INI_WIDTH          = "INI_WIDTH";
    final String INI_HEIGHT         = "INI_HEIGHT";
    final String INI_WINDOW_STATE   = "INI_WINDOW_STATE";
    final String INI_COMUMN         = "INI_COMUMN_";
    final String INI_DEVICE_SELECT  = "DEVICE_SELECT";
    final String INI_FONT_SIZE      = "FONT_SIZE";
    final String INI_TEXT_ENCODE    = "TEXT_ENCODE";
    final String INI_CMD_SELECT     = "CMD_SELECT";
    final String INI_CHECK          = "CHK_";
    final String INI_FONT_DEFAULT   = "FONT_DEFAULT";
    boolean      m_bFontIsDefault   = true;
    boolean      m_bFontLoading     = true;    // 설정을 읽어 콤보를 바꾸는 동안은 사용자의 선택으로 보지 않는다.
    final String INI_PANEL_BOOKMARK = "PANEL_BOOKMARK";
    final String INI_PANEL_FILTER   = "PANEL_FILTER";
    final String INI_PANEL_SETTING  = "PANEL_SETTING";
    
    void loadCmd()
    {
        try
        {
            Properties p = new Properties();
            
            // ini 파일 읽기
            p.load(new FileInputStream(INI_FILE_CMD));
            
            T.d("p.getProperty(INI_CMD_COUNT) = " + p.getProperty(INI_CMD_COUNT));
            int nCount = Integer.parseInt(p.getProperty(INI_CMD_COUNT));
            T.d("nCount = " + nCount);
            for(int nIndex = 0; nIndex < nCount; nIndex++)
            {
                T.d("CMD = " + INI_CMD + nIndex);
                m_comboCmd.addItem(p.getProperty(INI_CMD + nIndex));
            }
        }
        catch(Exception e)
        {
            System.out.println(e);
        }
    }
    
    void loadColor()
    {
        try
        {
            Properties p = new Properties();
            
            p.load(new FileInputStream(INI_FILE_COLOR));
            
            LogColor.COLOR_0 = Integer.parseInt(p.getProperty(INI_COLOR_0).replace("0x", ""), 16);
            LogColor.COLOR_1 = Integer.parseInt(p.getProperty(INI_COLOR_1).replace("0x", ""), 16);
            LogColor.COLOR_2 = Integer.parseInt(p.getProperty(INI_COLOR_2).replace("0x", ""), 16);
            LogColor.COLOR_ERROR = LogColor.COLOR_3 = Integer.parseInt(p.getProperty(INI_COLOR_3).replace("0x", ""), 16);
            LogColor.COLOR_WARN  = LogColor.COLOR_4 = Integer.parseInt(p.getProperty(INI_COLOR_4).replace("0x", ""), 16);
            LogColor.COLOR_5 = Integer.parseInt(p.getProperty(INI_COLOR_5).replace("0x", ""), 16);
            LogColor.COLOR_INFO  = LogColor.COLOR_6 = Integer.parseInt(p.getProperty(INI_COLOR_6).replace("0x", ""), 16);
            LogColor.COLOR_DEBUG = LogColor.COLOR_7 = Integer.parseInt(p.getProperty(INI_COLOR_7).replace("0x", ""), 16);
            LogColor.COLOR_FATAL = LogColor.COLOR_8 = Integer.parseInt(p.getProperty(INI_COLOR_8).replace("0x", ""), 16);
            
            int nCount = Integer.parseInt(p.getProperty( INI_HIGILIGHT_COUNT, "0" ));
            if(nCount > 0)
            {
                LogColor.COLOR_HIGHLIGHT = new String[nCount];
                for(int nIndex = 0; nIndex < nCount; nIndex++)
                    LogColor.COLOR_HIGHLIGHT[nIndex] = p.getProperty(INI_HIGILIGHT_ + nIndex).replace("0x", "");
            }
            else
            {
                LogColor.COLOR_HIGHLIGHT = new String[1];
                LogColor.COLOR_HIGHLIGHT[0] = "ffff";
            }
        }
        catch(Exception e)
        {
            System.out.println(e);
        }
    }
    
    void saveColor()
    {
        try
        {
            Properties p = new Properties();

            p.setProperty(INI_COLOR_0, "0x" + Integer.toHexString(LogColor.COLOR_0).toUpperCase());
            p.setProperty(INI_COLOR_1, "0x" + Integer.toHexString(LogColor.COLOR_1).toUpperCase());
            p.setProperty(INI_COLOR_2, "0x" + Integer.toHexString(LogColor.COLOR_2).toUpperCase());
            p.setProperty(INI_COLOR_3, "0x" + Integer.toHexString(LogColor.COLOR_3).toUpperCase());
            p.setProperty(INI_COLOR_4, "0x" + Integer.toHexString(LogColor.COLOR_4).toUpperCase());
            p.setProperty(INI_COLOR_5, "0x" + Integer.toHexString(LogColor.COLOR_5).toUpperCase());
            p.setProperty(INI_COLOR_6, "0x" + Integer.toHexString(LogColor.COLOR_6).toUpperCase());
            p.setProperty(INI_COLOR_7, "0x" + Integer.toHexString(LogColor.COLOR_7).toUpperCase());
            p.setProperty(INI_COLOR_8, "0x" + Integer.toHexString(LogColor.COLOR_8).toUpperCase());

            if(LogColor.COLOR_HIGHLIGHT != null)
            {
                p.setProperty(INI_HIGILIGHT_COUNT, "" + LogColor.COLOR_HIGHLIGHT.length);
                for(int nIndex = 0; nIndex < LogColor.COLOR_HIGHLIGHT.length; nIndex++)
                    p.setProperty(INI_HIGILIGHT_ + nIndex, "0x" + LogColor.COLOR_HIGHLIGHT[nIndex].toUpperCase());
            }

            p.store( new FileOutputStream(INI_FILE_COLOR), "done.");
        }
        catch(Exception e)
        {
            e.printStackTrace();
        }
    }
    
    void loadFilter()
    {
        try
        {
            Properties p = new Properties();
            
            // ini 파일 읽기
            p.load(new FileInputStream(INI_FILE));
            
            // Key 값 읽기
            String strFontType = p.getProperty(INI_FONT_TYPE);
            if(strFontType != null && strFontType.length() > 0)
                m_jcFontType.setSelectedItem(p.getProperty(INI_FONT_TYPE));
            m_tfFindWord.setText(p.getProperty(INI_WORD_FIND));
            m_tfRemoveWord.setText(p.getProperty(INI_WORD_REMOVE));
            m_tfShowTag.setText(p.getProperty(INI_TAG_SHOW));
            m_tfRemoveTag.setText(p.getProperty(INI_TAG_REMOVE));
            m_tfShowPid.setText(p.getProperty(INI_PID_SHOW));
            m_tfShowTid.setText(p.getProperty(INI_TID_SHOW));
            m_tfHighlight.setText(p.getProperty(INI_HIGHLIGHT));
            m_tfAdbPath.setText(p.getProperty(INI_ADBPATH));
            m_nWinWidth  = Integer.parseInt( p.getProperty( INI_WIDTH ));
            m_nWinHeight = Integer.parseInt( p.getProperty( INI_HEIGHT ));
            m_nWindState = Integer.parseInt( p.getProperty( INI_WINDOW_STATE ));
            m_comboDeviceCmd.setSelectedIndex(Integer.parseInt( p.getProperty(INI_DEVICE_SELECT)));
            
            for(int nIndex = 0; nIndex < LogFilterTableModel.COMUMN_MAX; nIndex++)
            {
                LogFilterTableModel.setColumnWidth( nIndex, Integer.parseInt( p.getProperty( INI_COMUMN + nIndex) ) );
            }
        }
        catch(Exception e)
        {
            System.out.println(e);
        }
    }
    
    // 저장/복원 대상 체크박스 (이름은 ini 의 CHK_xxx 키로 사용)
    final String[] OPTION_CHECK_NAMES = {
        "FIND", "REMOVE", "SHOW_TAG", "REMOVE_TAG", "SHOW_PID", "SHOW_TID", "HIGHLIGHT", "ADBPATH",
        "CLM_BOOKMARK", "CLM_LINE", "CLM_DATE", "CLM_TIME", "CLM_LOGLV", "CLM_PID", "CLM_THREAD", "CLM_TAG", "CLM_MESSAGE"
    };

    JCheckBox[] getOptionCheckBoxes()
    {
        return new JCheckBox[] {
            m_chkEnableFind, m_chkEnableRemove, m_chkEnableShowTag, m_chkEnableRemoveTag, m_chkEnableShowPid, m_chkEnableShowTid, m_chkEnableHighlight, m_chkEnableAdbPath,
            m_chkClmBookmark, m_chkClmLine, m_chkClmDate, m_chkClmTime, m_chkClmLogLV, m_chkClmPid, m_chkClmThread, m_chkClmTag, m_chkClmMessage
        };
    }

    // Log filter(레벨) 체크 상태는 Android / iOS 를 따로 기억한다.
    final String[]  LOG_LV_NAMES     = { "LV_VERBOSE", "LV_DEBUG", "LV_INFO", "LV_WARN", "LV_ERROR", "LV_FATAL" };
    // iOS 는 Notice(Info) / Fault(Warn) / Error 만 존재하므로 나머지 체크박스는 숨긴다.
    final boolean[] IOS_LOG_LV_USED  = { false, false, true, true, true, false };
    final String    INI_CHECK_IOS    = "CHK_IOS_";
    boolean[]       m_arLogLVAndroid = { true, true, true, true, true, true };
    boolean[]       m_arLogLVIos     = { true, true, true, true, true, true };
    int             m_nLogLVPlatform = -1;   // 현재 체크박스에 표시 중인 플랫폼 (-1: 미적용)

    JCheckBox[] getLogLVCheckBoxes()
    {
        return new JCheckBox[] { m_chkVerbose, m_chkDebug, m_chkInfo, m_chkWarn, m_chkError, m_chkFatal };
    }

    // 현재 체크박스 상태를 표시 중인 플랫폼의 값으로 보관한다.
    void storeLogLV()
    {
        if(m_nLogLVPlatform < 0 || m_chkVerbose == null) return;

        boolean bIos = (m_nLogLVPlatform == DEVICES_IOS);
        JCheckBox[] arCheck = getLogLVCheckBoxes();
        for(int nIndex = 0; nIndex < arCheck.length; nIndex++)
        {
            if(bIos)
            {
                if(IOS_LOG_LV_USED[nIndex]) m_arLogLVIos[nIndex] = arCheck[nIndex].isSelected();
            }
            else
                m_arLogLVAndroid[nIndex] = arCheck[nIndex].isSelected();
        }
    }

    // 선택된 플랫폼(Android / iOS)에 맞게 레벨 체크박스를 표시하고, 그 플랫폼의 체크 상태를 복원한다.
    void applyLogLVPlatform()
    {
        if(m_chkVerbose == null || m_comboDeviceCmd == null) return;

        storeLogLV();

        boolean bIos = (m_comboDeviceCmd.getSelectedIndex() == DEVICES_IOS);
        m_nLogLVPlatform = -1;   // 아래 setSelected 중에는 보관하지 않는다.

        JCheckBox[] arCheck = getLogLVCheckBoxes();
        for(int nIndex = 0; nIndex < arCheck.length; nIndex++)
        {
            boolean bUsed = !bIos || IOS_LOG_LV_USED[nIndex];
            arCheck[nIndex].setVisible(bUsed);
            // 숨긴 레벨은 항상 선택 상태로 둔다. (보이는 것을 모두 체크하면 전체 표시가 되도록)
            arCheck[nIndex].setSelected(bUsed ? (bIos ? m_arLogLVIos[nIndex] : m_arLogLVAndroid[nIndex]) : true);
        }
        m_chkInfo.setText(bIos ? "Notice" : "Info");
        m_chkWarn.setText(bIos ? "Fault" : "Warn");

        // 레벨 버튼은 그 레벨의 로그 글자색(LogFilterColor.ini)과 같은 색으로 표시한다.
        // iOS 의 Notice 줄은 기본색으로 표시되므로 버튼도 기본색(회색)이다.
        FlatUI.pill(m_chkVerbose, FlatUI.PILL_GRAY);
        FlatUI.pill(m_chkDebug,   FlatUI.pillFromLogColor(LogColor.COLOR_DEBUG));
        FlatUI.pill(m_chkInfo,    bIos ? FlatUI.PILL_GRAY : FlatUI.pillFromLogColor(LogColor.COLOR_INFO));
        FlatUI.pill(m_chkWarn,    FlatUI.pillFromLogColor(LogColor.COLOR_WARN));
        FlatUI.pill(m_chkError,   FlatUI.pillFromLogColor(LogColor.COLOR_ERROR));
        FlatUI.pill(m_chkFatal,   FlatUI.pillFromLogColor(LogColor.COLOR_FATAL));

        // Cmd(logcat 옵션)는 Android 전용
        if(m_jpCmd != null)
            m_jpCmd.setVisible(!bIos);
        updateDeviceButton();

        m_nLogLVPlatform = bIos ? DEVICES_IOS : DEVICES_ANDROID;
    }

    // 폰트 크기, 인코딩, Cmd, 체크박스 상태를 복원한다. (이전 버전의 ini 에는 키가 없으므로 없으면 현재 값을 유지)
    void loadOption()
    {
        try
        {
            Properties p = new Properties();
            p.load(new FileInputStream(INI_FILE));

            String strFontSize = p.getProperty(INI_FONT_SIZE);
            if(strFontSize != null)
            {
                try
                {
                    int nFontSize = Integer.parseInt(strFontSize.trim());
                    if(nFontSize > 0)
                    {
                        m_tfFontSize.setText("" + nFontSize);
                        m_tbLogTable.setFontSize(nFontSize);
                    }
                }
                catch(NumberFormatException e) {}
            }

            // 기본 글꼴 : Menlo (없는 OS 에서는 Consolas 등 고정폭 글꼴)
            // 사용자가 Settings 에서 직접 고르기 전까지는 기본 글꼴을 따른다.
            String strFontDefault = p.getProperty(INI_FONT_DEFAULT);
            Object currentFont = m_jcFontType.getSelectedItem();
            if(strFontDefault != null)
                m_bFontIsDefault = "1".equals(strFontDefault.trim());
            else   // 이전 버전의 ini : 예전 기본값을 그대로 쓰고 있으면 기본 글꼴로 본다.
                m_bFontIsDefault = "Dialog".equals(currentFont) || "Menlo".equals(currentFont) || "D2Coding".equals(currentFont);
            if(m_bFontIsDefault)
                m_jcFontType.setSelectedItem(FlatUI.monoFamily());

            setComboIndex(m_comboEncode, p.getProperty(INI_TEXT_ENCODE));
            setComboIndex(m_comboCmd,    p.getProperty(INI_CMD_SELECT));

            setBookmarkPanelVisible("1".equals(p.getProperty(INI_PANEL_BOOKMARK, "0").trim()));
            setPanelVisible(!"0".equals(p.getProperty(INI_PANEL_FILTER, "1").trim()),
                            "1".equals(p.getProperty(INI_PANEL_SETTING, "0").trim()));

            JCheckBox[] arCheck = getOptionCheckBoxes();
            for(int nIndex = 0; nIndex < arCheck.length; nIndex++)
            {
                String strValue = p.getProperty(INI_CHECK + OPTION_CHECK_NAMES[nIndex]);
                if(strValue != null)
                    arCheck[nIndex].setSelected("1".equals(strValue.trim()));   // ItemListener 가 필터/컬럼에 반영한다.
            }

            for(int nIndex = 0; nIndex < LOG_LV_NAMES.length; nIndex++)
            {
                String strValue = p.getProperty(INI_CHECK + LOG_LV_NAMES[nIndex]);
                if(strValue != null) m_arLogLVAndroid[nIndex] = "1".equals(strValue.trim());
                strValue = p.getProperty(INI_CHECK_IOS + LOG_LV_NAMES[nIndex]);
                if(strValue != null) m_arLogLVIos[nIndex] = "1".equals(strValue.trim());
            }
        }
        catch(Exception e)
        {
            System.out.println(e);
        }

        m_nLogLVPlatform = -1;   // 방금 읽은 값을 현재 체크박스 상태로 덮어쓰지 않는다.
        applyLogLVPlatform();
        updatePanelToggleText();
        m_bFontLoading = false;
    }

    void setComboIndex(JComboBox combo, String strIndex)
    {
        if(strIndex == null) return;
        try
        {
            int nIndex = Integer.parseInt(strIndex.trim());
            if(nIndex >= 0 && nIndex < combo.getItemCount())
                combo.setSelectedIndex(nIndex);
        }
        catch(NumberFormatException e) {}
    }

    void saveFilter()
    {
        try
        {
            m_nWinWidth  = m_nLastWidth;
            m_nWinHeight = m_nLastHeight;
            m_nWindState = getExtendedState();
            T.d("m_nWindState = " + m_nWindState);
            
            Properties p = new Properties();
//            p.setProperty( INI_LAST_DIR, m_strLastDir );
            p.setProperty(INI_FONT_TYPE,   (String)m_jcFontType.getSelectedItem());
            p.setProperty(INI_WORD_FIND,   m_tfFindWord.getText());
            p.setProperty(INI_WORD_REMOVE, m_tfRemoveWord.getText());
            p.setProperty(INI_TAG_SHOW,    m_tfShowTag.getText());
            p.setProperty(INI_TAG_REMOVE,  m_tfRemoveTag.getText());
            p.setProperty(INI_PID_SHOW,    m_tfShowPid.getText());
            p.setProperty(INI_TID_SHOW,    m_tfShowTid.getText());
            p.setProperty(INI_HIGHLIGHT,   m_tfHighlight.getText());
            p.setProperty(INI_ADBPATH,   m_tfAdbPath.getText());
            p.setProperty(INI_WIDTH,       "" + m_nWinWidth);
            p.setProperty(INI_HEIGHT,      "" + m_nWinHeight);
            p.setProperty(INI_WINDOW_STATE,"" + m_nWindState);
            p.setProperty(INI_DEVICE_SELECT, "" + m_comboDeviceCmd.getSelectedIndex());
            p.setProperty(INI_FONT_SIZE,   m_tfFontSize.getText());
            p.setProperty(INI_TEXT_ENCODE, "" + m_comboEncode.getSelectedIndex());
            p.setProperty(INI_CMD_SELECT,  "" + m_comboCmd.getSelectedIndex());
            p.setProperty(INI_FONT_DEFAULT,  m_bFontIsDefault ? "1" : "0");
            p.setProperty(INI_PANEL_BOOKMARK, m_tbtnBookmark.isSelected() ? "1" : "0");
            p.setProperty(INI_PANEL_FILTER,  m_tbtnFilter.isSelected() ? "1" : "0");
            p.setProperty(INI_PANEL_SETTING, m_tbtnSetting.isSelected() ? "1" : "0");

            JCheckBox[] arCheck = getOptionCheckBoxes();
            for(int nIndex = 0; nIndex < arCheck.length; nIndex++)
                p.setProperty(INI_CHECK + OPTION_CHECK_NAMES[nIndex], arCheck[nIndex].isSelected() ? "1" : "0");

            storeLogLV();
            for(int nIndex = 0; nIndex < LOG_LV_NAMES.length; nIndex++)
            {
                p.setProperty(INI_CHECK + LOG_LV_NAMES[nIndex], m_arLogLVAndroid[nIndex] ? "1" : "0");
                if(IOS_LOG_LV_USED[nIndex])
                    p.setProperty(INI_CHECK_IOS + LOG_LV_NAMES[nIndex], m_arLogLVIos[nIndex] ? "1" : "0");
            }

            for(int nIndex = 0; nIndex < LogFilterTableModel.COMUMN_MAX; nIndex++)
            {
                // 숨김 컬럼(너비 0)은 마지막으로 알고 있는 너비를 유지한다.
                int nColWidth = m_tbLogTable.getColumnWidth(nIndex);
                if(nColWidth <= 0) nColWidth = LogFilterTableModel.ColWidth[nIndex];
                p.setProperty(INI_COMUMN + nIndex, "" + nColWidth);
            }
            p.store( new FileOutputStream(INI_FILE), "done.");
        }
        catch(Exception e)
        {
            e.printStackTrace();
        }
    }
    
    void addDesc(String strMessage)
    {
        LogInfo logInfo = new LogInfo();
        logInfo.m_strLine = "" + (m_arLogInfoAll.size() + 1);
        logInfo.m_strMessage = strMessage;
        m_arLogInfoAll.add(logInfo);
    }

    void addDesc()
    {
        addDesc(VERSION);
        addDesc("");
        addDesc("Version 3.0.1 : 받은 로그를 jar 옆 log 폴더(.app 이면 앱 옆 'LogFilter log' 폴더)에 저장, 'Show in Finder' 도 그 폴더를 엶 (2026.12.07)" + MODIFIER);
        addDesc("Version 3.0.0 : 화면 디자인 변경 (툴바, 접이식 필터/설정, 북마크 목록 패널), 필터에 '&' (AND) 지원 (예: A&B|C) (2026.12.01)" + MODIFIER);
        addDesc("Version 3.0.0 : [iOS] 한글/이모지 깨짐 수정, 로그 레벨 필터 지원, Highlight 표시 오류 수정, 옵션/컬럼 너비 저장 (2026.12.01)" + MODIFIER);
        addDesc("Version 2.3.17 :[iOS] Newtork device 와 연동 처리 (2023.12.12)" + MODIFIER_PREV);
        addDesc("Version 2.3.16 : Message column 에 Tooltip 표시 추가 (2023.10.17)" + MODIFIER_PREV);
        addDesc("Version 2.3.15 : 'New Window' 기능 추가 (2023.09.07)" + MODIFIER_PREV);
        addDesc("Version 2.3.14 : iOS Console 로그 처리 수정 네번째 (2023.08.29)" + MODIFIER_PREV);
        addDesc("Version 2.3.13 : iOS 의 유형 색상 처리 (2023.08.29)" + MODIFIER_PREV);
        addDesc("Version 2.3.12 : iOS Console 로그 처리 수정 세번째 (2023.08.28)" + MODIFIER_PREV);
        addDesc("Version 2.3.11 : iOS Console 로그 처리 수정 두번째 (2023.08.23)" + MODIFIER_PREV);
        addDesc("Version 2.3.10 : iOS Console 로그 처리 수정 (2023.08.17)" + MODIFIER_PREV);
        addDesc("Version 2.3.9 : Device Select 초기값 변경 & 설정 저장 (2023.08.17)" + MODIFIER_PREV);
        addDesc("Version 2.3.8 : 실시간 로그 확인 시에는 로그에 현재 시간 (밀리초) 표시 (2023.08.11)" + MODIFIER_PREV);
        addDesc("Version 2.3.7 : 다중 Path 지원 (구분자 ';'): " + MODIFIER_PREV);
        addDesc("Version 2.3.6 : 문자열 검색 시 문자열이 일부 보이지 않는 문제 수정: " + MODIFIER_PREV);
        addDesc("Version 2.3.5 : Find 문자열 대소문자 구분없이 색상 표시 처리 (For iOS): " + MODIFIER_PREV);
        addDesc("Version 2.3.4 : Path 설정 처리 (For iOS): " + MODIFIER_PREV);
        addDesc("Version 2.3.3 : 다중 Device 처리 (For iOS): " + MODIFIER_PREV);
        addDesc("Version 2.3.2 : 로그 출력 버그 수정 (For iOS): " + MODIFIER_PREV);
        addDesc("Version 2.3.1 : 일부 전달된 로그 표시 처리 (For iOS): " + MODIFIER_PREV);
        addDesc("Version 2.3 : idevicesyslog 기능 추가 (For iOS): " + MODIFIER_PREV);
        addDesc("Version 2.2 : Open Log Foler 추가: " + MODIFIER_PREV);
        addDesc("Version 2.1 : Log file Size 가 0 인 경우 파일 삭제: " + MODIFIER_PREV);
        addDesc("Version 2.0 : Adb Path 추가: " + MODIFIER_PREV);
        addDesc("Version 1.8 : java -jar LogFilter_xx.jar [filename] 추가");
        addDesc("Version 1.7 : copy시 보이는 column만 clipboard에 복사(Line 제외)");
        addDesc("Version 1.6 : cmd콤보박스 길이 고정");
        addDesc("Version 1.5 : Highlight color list추가()");
        addDesc("   - LogFilterColor.ini 에 카운트와 값 넣어 주시면 됩니다.");
        addDesc("   - ex)INI_HIGILIGHT_COUNT=2");
        addDesc("   -    INI_COLOR_HIGILIGHT_0=0xFFFF");
        addDesc("   -    INI_COLOR_HIGILIGHT_1=0x00FF");
        addDesc("Version 1.4 : 창크기 저장");
        addDesc("Version 1.3 : recent file 및 open메뉴추가");
        addDesc("Version 1.2 : Tid 필터 추가");
        addDesc("Version 1.1 : Level F 추가");
        addDesc("Version 1.0 : Pid filter 추가");
        addDesc("Version 0.9 : Font type 추가");
        addDesc("Version 0.8 : 필터체크 박스 추가");
        addDesc("Version 0.7 : 커널로그 파싱/LogFilter.ini에 컬러정의(0~7)");
        addDesc("Version 0.6 : 필터 대소문 무시");
        addDesc("Version 0.5 : 명령어 ini파일로 저장");
        addDesc("Version 0.4 : add thread option, filter 저장");
        addDesc("Version 0.3 : 단말 선택 안되는 문제 수정");
        addDesc("");
        addDesc("[Tag]");
        addDesc("Alt+L/R Click : Show/Remove tag");
        addDesc("");
        addDesc("[Bookmark]");
        addDesc("Ctrl+F2/double click: bookmark toggle");
        addDesc("F2 : pre bookmark");
        addDesc("F3 : next bookmark");
        addDesc("");
        addDesc("[Copy]");
        addDesc("Ctrl+c : row copy");
        addDesc("right click : cloumn copy");
        addDesc("");
        addDesc("[New version]");
        addDesc("http://blog.naver.com/iookill/140135139931");
    }

    /**
     * @param nIndex    실제 리스트의 인덱스
     * @param nLine     m_strLine
     * @param bBookmark
     */
    void bookmarkItem(int nIndex, int nLine, boolean bBookmark)
    {
        synchronized(FILTER_LOCK)
        {
            LogInfo logInfo = m_arLogInfoAll.get(nLine);
            logInfo.m_bMarked = bBookmark;
            m_arLogInfoAll.set(nLine, logInfo);

            if(logInfo.m_bMarked)
            {
                m_hmBookmarkAll.put(nLine, nLine);
                if(m_bUserFilter)
                    m_hmBookmarkFiltered.put(nLine, nIndex);
            }
            else
            {
                m_hmBookmarkAll.remove(nLine);
                if(m_bUserFilter)
                    m_hmBookmarkFiltered.remove(nLine);
            }
        }
        m_ipIndicator.repaint();
    }

    void clearData()
    {
        m_arTagInfo.clear();
        m_arLogInfoAll.clear();
        m_arLogInfoFiltered.clear();
        m_hmBookmarkAll.clear();
        m_hmBookmarkFiltered.clear();
        m_hmErrorAll.clear();
        m_hmErrorFiltered.clear();
    }

    void createComponent()
    {
    }

    Component getBookmarkPanel()
    {
        JPanel jp = new JPanel();
        jp.setLayout(new BorderLayout());

//        //iookill
//        m_tmTagTableModel = new TagFilterTableModel();
//        m_tmTagTableModel.setData(m_arTagInfo);
//        m_tbTagTable = new TagTable(m_tmTagTableModel, this);
//
//        m_scrollVTagBar = new JScrollPane(m_tbTagTable);
//        m_scrollVTagBar.setPreferredSize(new Dimension(182,50));
//        // show list
//        jp.add(m_scrollVTagBar, BorderLayout.WEST);

        m_ipIndicator = new IndicatorPanel(this);
        m_ipIndicator.setData(m_arLogInfoAll, m_hmBookmarkAll, m_hmErrorAll);
        jp.add(m_ipIndicator, BorderLayout.CENTER);
        return jp;
    }

    Component getCmdPanel()
    {
        JPanel jpOptionDevice = new JPanel();
        jpOptionDevice.setBorder(BorderFactory.createTitledBorder("Device select"));
        jpOptionDevice.setLayout(new BorderLayout());
//        jpOptionDevice.setPreferredSize(new Dimension(200, 100));

        JPanel jpCmd = new JPanel();
        m_comboDeviceCmd = new JComboBox();
        m_comboDeviceCmd.addItem(COMBO_ANDROID);
        m_comboDeviceCmd.addItem(COMBO_IOS);
//        m_comboDeviceCmd.addItem(CUSTOM_COMMAND);
        
        // 기본 설정을 iOS 로 변경
        m_comboDeviceCmd.setSelectedIndex(DEVICES_IOS);
        
        m_comboDeviceCmd.addItemListener(new ItemListener()
        {
            public void itemStateChanged(ItemEvent e)
            {
                if(e.getStateChange() != ItemEvent.SELECTED) return;

                DefaultListModel listModel = (DefaultListModel)m_lDeviceList.getModel();
                listModel.clear();
                if (e.getItem().equals(COMBO_CUSTOM_COMMAND)) {
                    m_comboDeviceCmd.setEditable(true);
                } else {
                    m_comboDeviceCmd.setEditable(false);
                }
                setProcessCmd(m_comboDeviceCmd.getSelectedIndex(), m_strSelectedDevice);
                applyLogLVPlatform();
            }
        });

        final DefaultListModel listModel = new DefaultListModel();
        m_btnDevice = new JButton("OK");
        m_btnDevice.setMargin(new Insets(0, 0, 0, 0));
        m_btnDevice.addActionListener(m_alButtonListener);

        jpCmd.add(m_comboDeviceCmd);
        jpCmd.add(m_btnDevice);

        jpOptionDevice.add(jpCmd, BorderLayout.NORTH);

        m_lDeviceList = new JList(listModel);
        JScrollPane vbar = new JScrollPane(m_lDeviceList);
        vbar.setPreferredSize(new Dimension(100,50));
        m_lDeviceList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        m_lDeviceList.addListSelectionListener(new ListSelectionListener()
        {
            public void valueChanged(ListSelectionEvent e)
            {
                JList deviceList = (JList)e.getSource();
                Object selectedItem = (Object)deviceList.getSelectedValue();
                m_strSelectedDevice = "";
                if(selectedItem != null)
                {
                    m_strSelectedDevice = selectedItem.toString();
                    m_strSelectedDevice = m_strSelectedDevice.replace("\t", " ").replace("device", "").replace("offline", "");
                    setProcessCmd(m_comboDeviceCmd.getSelectedIndex(), m_strSelectedDevice);
                }
            }
        });
        jpOptionDevice.add(vbar);

        return jpOptionDevice;
    }

    void addTagList(String strTag)
    {
//        for(TagInfo tagInfo : m_arTagInfo)
//            if(tagInfo.m_strTag.equals(strTag))
//                return;
//        String strRemoveFilter = m_tbLogTable.GetFilterRemoveTag();
//        String strShowFilter = m_tbLogTable.GetFilterShowTag();
//        TagInfo tagInfo = new TagInfo();
//        tagInfo.m_strTag = strTag;
//        if(strRemoveFilter.contains(strTag))
//            tagInfo.m_bRemove = true;
//        if(strShowFilter.contains(strTag))
//            tagInfo.m_bShow = true;
//        m_arTagInfo.add(tagInfo);
//        m_tmTagTableModel.setData(m_arTagInfo);
//
//        m_tmTagTableModel.fireTableRowsUpdated(0, m_tmTagTableModel.getRowCount() - 1);
//        m_scrollVTagBar.validate();
//        m_tbTagTable.invalidate();
//        m_tbTagTable.repaint();
//            m_tbTagTable.changeSelection(0, 0, false, false);
    }

    void addLogInfo(LogInfo logInfo)
    {
        synchronized(FILTER_LOCK)
        {
            m_tbLogTable.setTagLength( logInfo.m_strTag.length() );
            m_arLogInfoAll.add(logInfo);
//            addTagList(logInfo.m_strTag);
            if(logInfo.m_strLogLV.equals("E") || logInfo.m_strLogLV.equals("ERROR"))
                m_hmErrorAll.put(Integer.parseInt(logInfo.m_strLine) - 1, Integer.parseInt(logInfo.m_strLine) - 1);

            if(m_bUserFilter)
            {
                if(m_ipIndicator.m_chBookmark.isSelected() || m_ipIndicator.m_chError.isSelected())
                {
                    boolean bAddFilteredArray = false;
                    if(logInfo.m_bMarked && m_ipIndicator.m_chBookmark.isSelected())
                    {
                        bAddFilteredArray = true;
                        m_hmBookmarkFiltered.put(Integer.parseInt(logInfo.m_strLine) - 1, m_arLogInfoFiltered.size());
                        if(logInfo.m_strLogLV.equals("E") || logInfo.m_strLogLV.equals("ERROR"))
                            m_hmErrorFiltered.put(Integer.parseInt(logInfo.m_strLine) - 1, m_arLogInfoFiltered.size());
                    }
                    if((logInfo.m_strLogLV.equals("E") || logInfo.m_strLogLV.equals("ERROR")) && m_ipIndicator.m_chError.isSelected())
                    {
                        bAddFilteredArray = true;
                        m_hmErrorFiltered.put(Integer.parseInt(logInfo.m_strLine) - 1, m_arLogInfoFiltered.size());
                        if(logInfo.m_bMarked)
                            m_hmBookmarkFiltered.put(Integer.parseInt(logInfo.m_strLine) - 1, m_arLogInfoFiltered.size());
                    }

                    if(bAddFilteredArray) m_arLogInfoFiltered.add(logInfo);
                }
                else if(checkLogLVFilter(logInfo)
                        && checkPidFilter(logInfo)
                        && checkTidFilter(logInfo)
                        && checkShowTagFilter(logInfo)
                        && checkRemoveTagFilter(logInfo)
                        && checkFindFilter(logInfo)
                        && checkRemoveFilter(logInfo))
                {
                    m_arLogInfoFiltered.add(logInfo);
                    if(logInfo.m_bMarked)
                        m_hmBookmarkFiltered.put(Integer.parseInt(logInfo.m_strLine) - 1, m_arLogInfoFiltered.size());
                    if(logInfo.m_strLogLV == "E" || logInfo.m_strLogLV == "ERROR")
                        if(logInfo.m_strLogLV.equals("E") || logInfo.m_strLogLV.equals("ERROR"))
                            m_hmErrorFiltered.put(Integer.parseInt(logInfo.m_strLine) - 1, m_arLogInfoFiltered.size());
                }
            }
        }
    }

    void addChangeListener()
    {
        m_tfAdbPath.getDocument().addDocumentListener(m_dlFilterListener);
        m_tfHighlight.getDocument().addDocumentListener(m_dlFilterListener);
        m_tfFindWord.getDocument().addDocumentListener(m_dlFilterListener);
        m_tfRemoveWord.getDocument().addDocumentListener(m_dlFilterListener);
        m_tfShowTag.getDocument().addDocumentListener(m_dlFilterListener);
        m_tfRemoveTag.getDocument().addDocumentListener(m_dlFilterListener);
        m_tfShowPid.getDocument().addDocumentListener(m_dlFilterListener);
        m_tfShowTid.getDocument().addDocumentListener(m_dlFilterListener);

        m_chkEnableFind.addItemListener(m_itemListener);
        m_chkEnableRemove.addItemListener(m_itemListener);
        m_chkEnableShowPid.addItemListener(m_itemListener);
        m_chkEnableShowTid.addItemListener(m_itemListener);
        m_chkEnableShowTag.addItemListener(m_itemListener);
        m_chkEnableRemoveTag.addItemListener(m_itemListener);
        m_chkEnableHighlight.addItemListener(m_itemListener);
        m_chkEnableAdbPath.addItemListener(m_itemListener);

        m_chkVerbose.addItemListener(m_itemListener);
        m_chkDebug.addItemListener(m_itemListener);
        m_chkInfo.addItemListener(m_itemListener);
        m_chkWarn.addItemListener(m_itemListener);
        m_chkError.addItemListener(m_itemListener);
        m_chkFatal.addItemListener(m_itemListener);
        m_chkClmBookmark.addItemListener(m_itemListener);
        m_chkClmLine.addItemListener(m_itemListener);
        m_chkClmDate.addItemListener(m_itemListener);
        m_chkClmTime.addItemListener(m_itemListener);
        m_chkClmLogLV.addItemListener(m_itemListener);
        m_chkClmPid.addItemListener(m_itemListener);
        m_chkClmThread.addItemListener(m_itemListener);
        m_chkClmTag.addItemListener(m_itemListener);
        m_chkClmMessage.addItemListener(m_itemListener);


        m_scrollVBar.getViewport().addChangeListener(new ChangeListener()
        {
            public void stateChanged(ChangeEvent e)
            {
//                m_ipIndicator.m_bDrawFull = false;
                if(getExtendedState() != JFrame.MAXIMIZED_BOTH)
                {
                    m_nLastWidth  = getWidth();
                    m_nLastHeight = getHeight();
                }
                m_ipIndicator.repaint();
            }
        });
    }

    Component getFilterPanel()
    {
        m_chkEnableFind         = new JCheckBox();
        m_chkEnableRemove       = new JCheckBox();
        m_chkEnableShowTag      = new JCheckBox();
        m_chkEnableRemoveTag    = new JCheckBox();
        m_chkEnableShowPid      = new JCheckBox();
        m_chkEnableShowTid      = new JCheckBox();
        m_chkEnableFind.setSelected(true);
        m_chkEnableRemove.setSelected(true);
        m_chkEnableShowTag.setSelected(true);
        m_chkEnableRemoveTag.setSelected(true);
        m_chkEnableShowPid.setSelected(true);
        m_chkEnableShowTid.setSelected(true);

        m_tfFindWord    = new JTextField();
        m_tfRemoveWord  = new JTextField();
        m_tfShowTag     = new JTextField();
        m_tfRemoveTag   = new JTextField();
        m_tfShowPid     = new JTextField();
        m_tfShowTid     = new JTextField();

        JPanel jpMain = new JPanel(new BorderLayout());

        JPanel jpWordFilter = new JPanel(new BorderLayout());
        jpWordFilter.setBorder(BorderFactory.createTitledBorder("Word filter"));

        JPanel jpFind = new JPanel(new BorderLayout());
        JLabel find = new JLabel();
        find.setText("        Find : ");
        jpFind.add(find, BorderLayout.WEST);
        jpFind.add(m_tfFindWord, BorderLayout.CENTER);
        jpFind.add(m_chkEnableFind, BorderLayout.EAST);

        JPanel jpRemove = new JPanel(new BorderLayout());
        JLabel remove = new JLabel();
        remove.setText("Remove : ");
        jpRemove.add(remove, BorderLayout.WEST);
        jpRemove.add(m_tfRemoveWord, BorderLayout.CENTER);
        jpRemove.add(m_chkEnableRemove, BorderLayout.EAST);

        jpWordFilter.add(jpFind, BorderLayout.NORTH);
        jpWordFilter.add(jpRemove);

        jpMain.add(jpWordFilter, BorderLayout.NORTH);

        JPanel jpTagFilter = new JPanel(new GridLayout(4, 1));
        jpTagFilter.setBorder(BorderFactory.createTitledBorder("Tag filter"));

        JPanel jpPid = new JPanel(new BorderLayout());
        JLabel pid = new JLabel();
        pid.setText("         Pid : ");
        jpPid.add(pid, BorderLayout.WEST);
        jpPid.add(m_tfShowPid, BorderLayout.CENTER);
        jpPid.add(m_chkEnableShowPid, BorderLayout.EAST);

        JPanel jpTid = new JPanel(new BorderLayout());
        JLabel tid = new JLabel();
        tid.setText("         Tid : ");
        jpTid.add(tid, BorderLayout.WEST);
        jpTid.add(m_tfShowTid, BorderLayout.CENTER);
        jpTid.add(m_chkEnableShowTid, BorderLayout.EAST);

        JPanel jpShow = new JPanel(new BorderLayout());
        JLabel show = new JLabel();
        show.setText("     Show : ");
        jpShow.add(show, BorderLayout.WEST);
        jpShow.add(m_tfShowTag, BorderLayout.CENTER);
        jpShow.add(m_chkEnableShowTag, BorderLayout.EAST);

        JPanel jpRemoveTag = new JPanel(new BorderLayout());
        JLabel removeTag = new JLabel();
        removeTag.setText("Remove : ");
        jpRemoveTag.add(removeTag, BorderLayout.WEST);
        jpRemoveTag.add(m_tfRemoveTag, BorderLayout.CENTER);
        jpRemoveTag.add(m_chkEnableRemoveTag, BorderLayout.EAST);

        jpTagFilter.add(jpPid);
        jpTagFilter.add(jpTid);
        jpTagFilter.add(jpShow);
        jpTagFilter.add(jpRemoveTag);

        jpMain.add(jpTagFilter, BorderLayout.CENTER);

        return jpMain;
    }

    Component getHighlightPanel()
    {
        m_chkEnableHighlight   = new JCheckBox();
        m_chkEnableHighlight.setSelected(true);

        m_tfHighlight   = new JTextField();

        JPanel jpMain = new JPanel(new BorderLayout());
        jpMain.setBorder(BorderFactory.createTitledBorder("Highlight"));

        JLabel jlHighlight = new JLabel();
        jlHighlight.setText(" Highlight : ");
        jpMain.add(jlHighlight, BorderLayout.WEST);
        jpMain.add(m_tfHighlight);
        jpMain.add(m_chkEnableHighlight, BorderLayout.EAST);

        return jpMain;
    }
    
    Component getAdbPathPanel()
    {
        m_chkEnableAdbPath   = new JCheckBox();
        m_chkEnableAdbPath.setSelected(true);

        m_tfAdbPath  = new JTextField();

        JPanel jpMain = new JPanel(new BorderLayout());
        jpMain.setBorder(BorderFactory.createTitledBorder("Path - Android(adb) / iOS(idevicesyslog)"));

        JLabel jlAdbPath = new JLabel();
        jlAdbPath.setText(" Path : ");
        jpMain.add(jlAdbPath, BorderLayout.WEST);
        jpMain.add(m_tfAdbPath);
        jpMain.add(m_chkEnableAdbPath, BorderLayout.EAST);

        return jpMain;
    }    

    Component getCheckPanel()
    {
        m_chkVerbose    = new JCheckBox();
        m_chkDebug      = new JCheckBox();
        m_chkInfo       = new JCheckBox();
        m_chkWarn       = new JCheckBox();
        m_chkError      = new JCheckBox();
        m_chkFatal      = new JCheckBox();

        m_chkClmBookmark= new JCheckBox();
        m_chkClmLine    = new JCheckBox();
        m_chkClmDate    = new JCheckBox();
        m_chkClmTime    = new JCheckBox();
        m_chkClmLogLV   = new JCheckBox();
        m_chkClmPid     = new JCheckBox();
        m_chkClmThread  = new JCheckBox();
        m_chkClmTag     = new JCheckBox();
        m_chkClmMessage = new JCheckBox();

        JPanel jpMain = new JPanel(new BorderLayout());

        JPanel jpLogFilter = new JPanel();
        jpLogFilter.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 0));
        jpLogFilter.setBorder(BorderFactory.createTitledBorder("Log filter"));
        m_chkVerbose.setText("Verbose");
        m_chkVerbose.setSelected(true);
        m_chkDebug.setText("Debug");
        m_chkDebug.setSelected(true);
        m_chkInfo.setText("Info");
        m_chkInfo.setSelected(true);
        m_chkWarn.setText("Warn");
        m_chkWarn.setSelected(true);
        m_chkError.setText("Error");
        m_chkError.setSelected(true);
        m_chkFatal.setText("Fatal");
        m_chkFatal.setSelected(true);
        jpLogFilter.add(m_chkVerbose);
        jpLogFilter.add(m_chkDebug);
        jpLogFilter.add(m_chkInfo);
        jpLogFilter.add(m_chkWarn);
        jpLogFilter.add(m_chkError);
        jpLogFilter.add(m_chkFatal);

        jpMain.add(jpLogFilter, BorderLayout.NORTH);

        JPanel jpShowColumn = new JPanel();
        jpShowColumn.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 0));
        jpShowColumn.setBorder(BorderFactory.createTitledBorder("Show column"));
        m_chkClmBookmark.setText("Mark");
        m_chkClmBookmark.setToolTipText("Bookmark");
        m_chkClmLine.setText("Line");
        m_chkClmLine.setSelected(true);
        m_chkClmDate.setText("Date");
        m_chkClmDate.setSelected(true);
        m_chkClmTime.setText("Time");
        m_chkClmTime.setSelected(true);
        m_chkClmLogLV.setText("LogLV");
        m_chkClmLogLV.setSelected(true);
        m_chkClmPid.setText("Pid");
        m_chkClmPid.setSelected(true);
        m_chkClmThread.setText("Thread");
        m_chkClmThread.setSelected(true);
        m_chkClmTag.setText("Tag");
        m_chkClmTag.setSelected(true);
        m_chkClmMessage.setText("Msg");
        m_chkClmMessage.setSelected(true);
        jpShowColumn.add(m_chkClmBookmark);
        jpShowColumn.add(m_chkClmLine);
        jpShowColumn.add(m_chkClmDate);
        jpShowColumn.add(m_chkClmTime);
        jpShowColumn.add(m_chkClmLogLV);
        jpShowColumn.add(m_chkClmPid);
        jpShowColumn.add(m_chkClmThread);
        jpShowColumn.add(m_chkClmTag);
        jpShowColumn.add(m_chkClmMessage);

        jpMain.add(jpShowColumn, BorderLayout.CENTER);

        // Highlight & Adb Path
        JPanel content = new JPanel();
        content.setLayout(new BorderLayout());
        content.add(getHighlightPanel(), BorderLayout.NORTH);
        content.add(getAdbPathPanel(), BorderLayout.SOUTH);
        
        jpMain.add(content, BorderLayout.SOUTH);

        return jpMain;
    }

    Component getOptionFilter()
    {
        JPanel optionFilter = new JPanel(new BorderLayout());

        optionFilter.add(getCmdPanel(), BorderLayout.WEST);
        optionFilter.add(getCheckPanel(), BorderLayout.EAST);
        optionFilter.add(getFilterPanel(), BorderLayout.CENTER);

        return optionFilter;
    }

    Component getOptionMenu()
    {
        JPanel optionMenu = new JPanel(new BorderLayout());
        JPanel optionWest = new JPanel();

        JLabel jlFontType = new JLabel("Font Type : ");
        m_jcFontType = new JComboBox();
        String fonts[] = GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames();
        m_jcFontType.addItem("Dialog");
        for ( int i = 0; i < fonts.length; i++ )
        {
            m_jcFontType.addItem(fonts[i]);
        }
        m_jcFontType.addActionListener(m_alButtonListener);
        m_jcFontType.addActionListener(new ActionListener()
        {
            public void actionPerformed(ActionEvent e)
            {
                // 사용자가 직접 글꼴을 고르면 그 글꼴을 유지한다.
                if(!m_bFontLoading) m_bFontIsDefault = false;
            }
        });


        JLabel jlFont = new JLabel("Font Size : ");
        m_tfFontSize = new JTextField(2);
        m_tfFontSize.setHorizontalAlignment(SwingConstants.RIGHT);
        m_tfFontSize.setText("12");

        m_btnSetFont = new JButton("OK");
        m_btnSetFont.setMargin(new Insets(0, 0, 0, 0));
        m_btnSetFont.addActionListener(m_alButtonListener);

        JLabel jlEncode = new JLabel("Text Encode : ");
        m_comboEncode = new JComboBox();
        m_comboEncode.addItem("UTF-8");
        m_comboEncode.addItem("Local");

        JLabel jlGoto = new JLabel("Goto : ");
        final JTextField tfGoto = new JTextField(6);
        m_tfGoto = tfGoto;
        tfGoto.setHorizontalAlignment(SwingConstants.RIGHT);
        tfGoto.addCaretListener(new CaretListener(){
            public void caretUpdate(CaretEvent e)
            {
                try
                {
                    int nIndex = Integer.parseInt(tfGoto.getText()) - 1;
                    m_tbLogTable.showRow(nIndex, false);
                }
                catch(Exception err)
                {
                }
            }
        });

        JLabel jlProcessCmd = new JLabel("Cmd : ");
        m_comboCmd = new JComboBox();
        m_comboCmd.setPreferredSize( new Dimension( 180, 25) );
//        m_comboCmd.setMaximumSize( m_comboCmd.getPreferredSize()  );
//        m_comboCmd.setSize( 20000, m_comboCmd.getHeight() );
//        m_comboCmd.addItem(ANDROID_THREAD_CMD);
//        m_comboCmd.addItem(ANDROID_DEFAULT_CMD);
//        m_comboCmd.addItem(ANDROID_RADIO_CMD);
//        m_comboCmd.addItem(ANDROID_EVENT_CMD);
//        m_comboCmd.addItem(ANDROID_CUSTOM_CMD);
//        m_comboCmd.addItemListener(new ItemListener()
//        {
//            public void itemStateChanged(ItemEvent e)
//            {
//                if(e.getStateChange() != ItemEvent.SELECTED) return;
//
//                if (e.getItem().equals(ANDROID_CUSTOM_CMD)) {
//                    m_comboCmd.setEditable(true);
//                } else {
//                    m_comboCmd.setEditable(false);
//                }
////                setProcessCmd(m_comboDeviceCmd.getSelectedIndex(), m_strSelectedDevice);
//            }
//        });

        m_btnClear = new JButton("Clear");
        m_btnClear.setMargin(new Insets(0, 0, 0, 0));
        m_btnClear.setEnabled(false);
        m_btnRun = new JButton("Run");
        m_btnRun.setMargin(new Insets(0, 0, 0, 0));

        m_tbtnPause = new JToggleButton("Pause");
        m_tbtnPause.setMargin(new Insets(0, 0, 0, 0));
        m_tbtnPause.setEnabled(false);
        m_btnStop = new JButton("Stop");
        m_btnStop.setMargin(new Insets(0, 0, 0, 0));
        m_btnStop.setEnabled(false);
        m_btnRun.addActionListener(m_alButtonListener);
        m_btnStop.addActionListener(m_alButtonListener);
        m_btnClear.addActionListener(m_alButtonListener);
        m_tbtnPause.addActionListener(m_alButtonListener);

        optionWest.add(jlFontType);
        optionWest.add(m_jcFontType);
        optionWest.add(jlFont);
        optionWest.add(m_tfFontSize);
        optionWest.add(m_btnSetFont);
        optionWest.add(jlEncode);
        optionWest.add(m_comboEncode);
        optionWest.add(jlGoto);
        optionWest.add(tfGoto);
        optionWest.add(jlProcessCmd);
        optionWest.add(m_comboCmd);
        optionWest.add(m_btnClear);
        optionWest.add(m_btnRun);
        optionWest.add(m_tbtnPause);
        optionWest.add(m_btnStop);

        optionMenu.add(optionWest, BorderLayout.WEST);
        
        JLabel versionLabel = new JLabel(VERSION + " " + MODIFIER + "   ");
        optionMenu.add(versionLabel, BorderLayout.EAST);
        
        return optionMenu;
    }

    // ---- 상단 영역 (툴바 + 접이식 필터 + 접이식 설정) ----
    JTextField                m_tfGoto;
    JButton                   m_btnDeviceSelect;
    javax.swing.JPopupMenu    m_popDevice;
    JToggleButton             m_tbtnFilter;
    JToggleButton             m_tbtnSetting;
    JPanel                    m_jpFilter;
    JPanel                    m_jpSetting;
    JPanel                    m_jpCmd;
    JLabel                    m_jlCount;
    JLabel                    m_jlInfo;
    boolean                   m_bDeviceAutoSelect;
    String                    m_strDeviceError;

    final String DEVICE_SELECT_TEXT = "Select device";

    // ---- 북마크(표시한 줄) 목록 ----
    BookmarkPanel             m_bookmarkPanel;
    JToggleButton             m_tbtnBookmark;

    void setBookmarkPanelVisible(boolean bVisible)
    {
        m_tbtnBookmark.setSelected(bVisible);
        m_bookmarkPanel.setVisible(bVisible);
        if(bVisible) m_bookmarkPanel.refresh();
        getContentPane().revalidate();
        getContentPane().repaint();
    }

    // 현재 표(필터 적용 상태)에서 해당 줄이 몇 번째 행인지 찾는다. 필터로 숨겨져 있으면 -1
    int findRowOfLine(int nLine)
    {
        int nLow = 0, nHigh = m_tmLogTableModel.getRowCount() - 1;
        try
        {
            while(nLow <= nHigh)
            {
                int nMid = (nLow + nHigh) >>> 1;
                int nValue = Integer.parseInt(m_tmLogTableModel.getRow(nMid).m_strLine) - 1;
                if(nValue == nLine) return nMid;
                if(nValue < nLine) nLow = nMid + 1;
                else nHigh = nMid - 1;
            }
        }
        catch(Exception e) {}
        return -1;
    }

    // 표시한 줄로 이동한다. (그 줄을 선택하고 화면 가운데로 스크롤)
    void jumpToLine(int nLine)
    {
        int nRow = findRowOfLine(nLine);
        if(nRow < 0)
        {
            setStatus("Line " + (nLine + 1) + " is hidden by the current filter");
            return;
        }
        m_tbLogTable.changeSelection(nRow, 0, false, false);
        java.awt.Rectangle cell = m_tbLogTable.getCellRect(nRow, 0, true);
        java.awt.Rectangle visible = m_tbLogTable.getVisibleRect();
        int nY = Math.max(0, cell.y - (visible.height - cell.height) / 2);
        m_tbLogTable.scrollRectToVisible(new java.awt.Rectangle(visible.x, nY, visible.width, visible.height));
        setStatus("Line " + (nLine + 1));
    }

    void removeBookmark(int nLine)
    {
        if(nLine < 0 || nLine >= m_arLogInfoAll.size()) return;
        bookmarkItem(findRowOfLine(nLine), nLine, false);
        m_tbLogTable.repaint();
    }

    void clearBookmarks()
    {
        ArrayList<Integer> arLine = new ArrayList<Integer>(m_hmBookmarkAll.keySet());
        for(int nIndex = 0; nIndex < arLine.size(); nIndex++)
            removeBookmark(arLine.get(nIndex).intValue());
    }

    // 컴포넌트들을 주어진 비율로 한 줄에 배치한다. (비율 0 은 고정 너비)
    JPanel makeRow(Component[] arComp, double[] arWeight)
    {
        JPanel jp = new JPanel(new java.awt.GridBagLayout());
        jp.setOpaque(false);
        java.awt.GridBagConstraints c = new java.awt.GridBagConstraints();
        c.gridy = 0;
        c.fill = java.awt.GridBagConstraints.HORIZONTAL;
        for(int nIndex = 0; nIndex < arComp.length; nIndex++)
        {
            c.gridx = nIndex;
            c.weightx = arWeight[nIndex];
            c.insets = new Insets(0, nIndex == 0 ? 0 : 8, 0, 0);
            jp.add(arComp[nIndex], c);
        }
        return jp;
    }

    JPanel makeFlow(int nAlign, int nGap)
    {
        JPanel jp = new JPanel(new FlowLayout(nAlign, nGap, 0));
        jp.setOpaque(false);
        return jp;
    }

    // 기기 ID(Android serial / iOS UDID) -> 기기 이름. 한 번 조회한 이름은 실행 중 계속 쓴다.
    final HashMap<String, String> m_hmDeviceName = new HashMap<String, String>();

    // 목록 항목("serial ", "UDID (USB)" 등)에서 기기 ID 만 꺼낸다.
    static String getDeviceKey(Object item)
    {
        String strText = String.valueOf(item).trim();
        int nSpace = strText.indexOf(' ');
        return nSpace > 0 ? strText.substring(0, nSpace) : strText;
    }

    // 외부 명령을 실행해 출력의 첫 줄을 돌려준다. 실패하거나 시간이 걸리면 null
    static String runForFirstLine(String[] arCmd, int nTimeoutMs)
    {
        Process process = null;
        try
        {
            process = new ProcessBuilder(arCmd).redirectErrorStream(true).start();
            if(!process.waitFor(nTimeoutMs, java.util.concurrent.TimeUnit.MILLISECONDS))
                return null;
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream(), "UTF-8"));
            String strLine = reader.readLine();
            reader.close();
            if(process.exitValue() != 0 || strLine == null) return null;
            strLine = strLine.trim();
            String strLower = strLine.toLowerCase();
            if(strLine.length() == 0 || strLine.equals("null") || strLower.startsWith("error") || strLower.contains("no device found") || strLower.startsWith("adb:"))
                return null;
            return strLine;
        }
        catch(Exception e)
        {
            return null;
        }
        finally
        {
            if(process != null) process.destroy();
        }
    }

    // 기기 ID -> 종류(폰 / 태블릿 / 워치 / TV / 차량), 에뮬레이터의 API 레벨
    final HashMap<String, DeviceInfo> m_hmDeviceInfo = new HashMap<String, DeviceInfo>();

    // 검색된 기기들의 이름과 종류를 조회한다. 한 번 조회한 기기는 다시 묻지 않는다.
    //   Android 실기기 : 사용자가 정한 기기 이름(없으면 모델명), ro.build.characteristics 로 종류
    //   에뮬레이터     : AVD 이름, AVD 설정 파일로 종류와 API 레벨
    //   iOS            : 기기 이름, DeviceClass 로 종류
    void lookupDeviceNames()
    {
        boolean bIos = (m_comboDeviceCmd.getSelectedIndex() == DEVICES_IOS);
        String strPath = getAdbPath();
        javax.swing.ListModel model = m_lDeviceList.getModel();
        for(int nIndex = 0; nIndex < model.getSize(); nIndex++)
        {
            String strItem = String.valueOf(model.getElementAt(nIndex));
            String strKey = getDeviceKey(strItem);
            if(strKey.length() == 0 || m_hmDeviceInfo.containsKey(strKey)) continue;
            if(strItem.contains("offline") || strItem.contains("unauthorized")) continue;   // 응답하지 않는 기기는 연결된 뒤에 조회한다.

            String strName;
            DeviceInfo info = new DeviceInfo();
            if(bIos)
            {
                boolean bNetwork = strItem.contains("(Network)");
                strName = runForFirstLine(bNetwork ? new String[] { strPath + "idevicename", "-n", "-u", strKey }
                                                   : new String[] { strPath + "idevicename", "-u", strKey }, 3000);
                info.m_nKind = DeviceInfo.kindFromIosClass(runForFirstLine(
                        bNetwork ? new String[] { strPath + "ideviceinfo", "-n", "-u", strKey, "-k", "DeviceClass" }
                                 : new String[] { strPath + "ideviceinfo", "-u", strKey, "-k", "DeviceClass" }, 3000));
            }
            else if(strKey.startsWith("emulator-"))
            {
                strName = runForFirstLine(new String[] { strPath + "adb", "-s", strKey, "emu", "avd", "name" }, 2000);
                if(strName != null)
                    info = DeviceInfo.loadAvd(strName);
                else
                    info.m_nKind = DeviceInfo.KIND_UNKNOWN;
            }
            else
            {
                strName = runForFirstLine(new String[] { strPath + "adb", "-s", strKey, "shell", "settings", "get", "global", "device_name" }, 2000);
                if(strName == null)
                    strName = runForFirstLine(new String[] { strPath + "adb", "-s", strKey, "shell", "getprop", "ro.product.model" }, 2000);
                info.m_nKind = DeviceInfo.kindFromCharacteristics(
                        runForFirstLine(new String[] { strPath + "adb", "-s", strKey, "shell", "getprop", "ro.build.characteristics" }, 2000));
            }
            if(strName != null)
                m_hmDeviceName.put(strKey, strName);
            m_hmDeviceInfo.put(strKey, info);
        }
    }

    // macOS 는 팝업 창을 살짝 투명하게 띄워 뒤의 글자가 비친다. 불투명하게 바꾼다.
    void makeDevicePopupOpaque()
    {
        Runnable apply = new Runnable()
        {
            public void run()
            {
                try
                {
                    java.awt.Window popupWindow = javax.swing.SwingUtilities.getWindowAncestor(m_popDevice);
                    if(popupWindow != null && popupWindow != LogFilterMain.this && popupWindow instanceof javax.swing.RootPaneContainer)
                        ((javax.swing.RootPaneContainer)popupWindow).getRootPane().putClientProperty("Window.alpha", Float.valueOf(1.0f));
                }
                catch(Exception e) {}
            }
        };
        apply.run();
        javax.swing.SwingUtilities.invokeLater(apply);   // 창이 다시 만들어진 직후에도 한 번 더 적용한다.
    }

    void updateDeviceButton()
    {
        if(m_btnDeviceSelect == null) return;

        boolean bIos = (m_comboDeviceCmd.getSelectedIndex() == DEVICES_IOS);
        Object selected = m_lDeviceList.getSelectedValue();
        String strDevice = (selected == null) ? DEVICE_SELECT_TEXT : selected.toString().trim();
        if(selected != null && m_hmDeviceName.get(getDeviceKey(selected)) != null)
            strDevice = m_hmDeviceName.get(getDeviceKey(selected));
        if(strDevice.length() > 30) strDevice = strDevice.substring(0, 28) + "..";
        m_btnDeviceSelect.setText((bIos ? "iOS" : "Android") + " · " + strDevice);
        m_btnDeviceSelect.setToolTipText(selected == null ? "Choose platform and device" : selected.toString());
        m_btnDeviceSelect.revalidate();
    }

    // Run 을 눌렀는데 기기를 고르지 않았으면 : 하나뿐이면 그 기기로 진행하고, 여러 대(또는 없음)이면 기기 선택 상자를 연다.
    // (기기가 여러 대일 때 고르지 않고 실행하면 adb 가 "more than one device" 로 바로 끝나서 아무것도 나오지 않는다)
    boolean ensureDeviceSelected()
    {
        if(m_lDeviceList.getSelectedIndex() >= 0) return true;

        searchDevices();
        if(m_lDeviceList.getSelectedIndex() >= 0) return true;

        setStatus("Select a device first");
        m_btnDeviceSelect.doClick();
        return false;
    }

    // 연결된 기기를 검색한다. 하나뿐이면 바로 선택한다.
    void searchDevices()
    {
        m_bDeviceAutoSelect = true;
        setDeviceList();
        lookupDeviceNames();
        if(m_lDeviceList.getModel().getSize() == 1)
            m_lDeviceList.setSelectedIndex(0);
        m_bDeviceAutoSelect = false;
        updateDeviceButton();
    }

    // 접힌 상태에서도 필터가 걸려 있는지 알 수 있도록 사용 중인 필터 수를 버튼에 표시한다.
    void updatePanelToggleText()
    {
        if(m_tbtnFilter == null) return;

        int nCount = 0;
        if(!m_tbtnFilter.isSelected())
        {
            JTextField[] arField = { m_tfFindWord, m_tfRemoveWord, m_tfShowTag, m_tfRemoveTag, m_tfShowPid, m_tfShowTid };
            JCheckBox[]  arCheck = { m_chkEnableFind, m_chkEnableRemove, m_chkEnableShowTag, m_chkEnableRemoveTag, m_chkEnableShowPid, m_chkEnableShowTid };
            for(int nIndex = 0; nIndex < arField.length; nIndex++)
                if(arCheck[nIndex].isSelected() && arField[nIndex].getText().length() > 0) nCount++;
            if(m_nFilterLogLV != LogInfo.LOG_LV_ALL) nCount++;
        }
        m_tbtnFilter.setText("Filters" + (nCount > 0 ? " (" + nCount + ")" : ""));
        m_tbtnFilter.putClientProperty(FlatUI.KEY_TRAIL, Integer.valueOf(m_tbtnFilter.isSelected() ? FlatUI.ICON_UP : FlatUI.ICON_DOWN));
        m_tbtnFilter.revalidate();
        m_tbtnFilter.repaint();
    }

    void setPanelVisible(boolean bFilter, boolean bSetting)
    {
        m_tbtnFilter.setSelected(bFilter);
        m_tbtnSetting.setSelected(bSetting);
        m_jpFilter.setVisible(bFilter);
        m_jpSetting.setVisible(bSetting);
        updatePanelToggleText();
        getContentPane().revalidate();
        getContentPane().repaint();
    }

    Component getOptionPanel()
    {
        // 기존 생성 함수로 컴포넌트와 리스너를 만든다. (반환되는 예전 배치의 패널은 사용하지 않고, 아래에서 새 배치로 옮긴다)
        getCmdPanel();
        getCheckPanel();
        getFilterPanel();
        getOptionMenu();

        // 1) 툴바 : 플랫폼·기기 선택 / 실행 / 열기 / 접기
        final JToggleButton segAndroid = new JToggleButton("Android");
        final JToggleButton segIos = new JToggleButton("iOS");
        segAndroid.setUI(new FlatUI.SegmentUI());
        segIos.setUI(new FlatUI.SegmentUI());
        javax.swing.ButtonGroup platformGroup = new javax.swing.ButtonGroup();
        platformGroup.add(segAndroid);
        platformGroup.add(segIos);
        JPanel segment = new FlatUI.SegmentPanel();
        segment.add(segAndroid);
        segment.add(segIos);

        FlatUI.DeviceRenderer deviceRenderer = new FlatUI.DeviceRenderer();
        deviceRenderer.m_hmName = m_hmDeviceName;
        deviceRenderer.m_hmInfo = m_hmDeviceInfo;
        m_lDeviceList.setCellRenderer(deviceRenderer);
        m_lDeviceList.setFixedCellHeight(42);
        m_lDeviceList.setBackground(FlatUI.BG);
        final JScrollPane deviceScroll = new JScrollPane(m_lDeviceList);
        deviceScroll.setBorder(BorderFactory.createEmptyBorder());
        deviceScroll.getViewport().setBackground(FlatUI.BG);
        deviceScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        final JLabel deviceEmpty = FlatUI.subLabel("No devices found");
        deviceEmpty.setBorder(BorderFactory.createEmptyBorder(12, 8, 12, 8));

        JPanel deviceCenter = new JPanel(new BorderLayout());
        deviceCenter.setOpaque(false);
        deviceCenter.add(deviceEmpty, BorderLayout.NORTH);
        deviceCenter.add(deviceScroll, BorderLayout.CENTER);

        JButton btnRefresh = new JButton("Refresh");
        FlatUI.button(btnRefresh, false, FlatUI.ICON_REFRESH, FlatUI.ICON_NONE);
        JPanel deviceBottom = makeFlow(FlowLayout.LEFT, 0);
        deviceBottom.add(btnRefresh);
        deviceBottom.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, FlatUI.LINE),
                BorderFactory.createEmptyBorder(8, 0, 0, 0)));

        JPanel deviceContent = new JPanel(new BorderLayout(0, 8));
        deviceContent.setBackground(FlatUI.BG);
        deviceContent.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        deviceContent.add(segment, BorderLayout.NORTH);
        deviceContent.add(deviceCenter, BorderLayout.CENTER);
        deviceContent.add(deviceBottom, BorderLayout.SOUTH);

        m_popDevice = new javax.swing.JPopupMenu();
        m_popDevice.setBorder(BorderFactory.createLineBorder(FlatUI.LINE_STRONG));
        m_popDevice.setBackground(FlatUI.BG);
        m_popDevice.add(deviceContent);

        m_btnDeviceSelect = new JButton();
        FlatUI.button(m_btnDeviceSelect, false, FlatUI.ICON_PHONE, FlatUI.ICON_DOWN);

        // 기기를 다시 검색하고 상자 크기를 목록 길이에 맞춘다.
        final Runnable refreshDevices = new Runnable()
        {
            public void run()
            {
                boolean bIos = (m_comboDeviceCmd.getSelectedIndex() == DEVICES_IOS);
                segIos.setSelected(bIos);
                segAndroid.setSelected(!bIos);
                searchDevices();
                int nCount = m_lDeviceList.getModel().getSize();
                deviceEmpty.setText(m_strDeviceError != null ? m_strDeviceError : "No devices found");
                deviceEmpty.setVisible(nCount == 0);
                deviceScroll.setVisible(nCount > 0);
                deviceScroll.setPreferredSize(new Dimension(300, Math.min(nCount, 5) * 42 + 2));
                deviceContent.setPreferredSize(null);
                Dimension size = deviceContent.getPreferredSize();
                deviceContent.setPreferredSize(new Dimension(Math.max(320, size.width), size.height));
                if(m_popDevice.isVisible())
                {
                    m_popDevice.pack();
                    makeDevicePopupOpaque();   // 크기가 바뀌면 창이 새로 만들어질 수 있다.
                }
            }
        };
        m_btnDeviceSelect.addActionListener(new ActionListener()
        {
            public void actionPerformed(ActionEvent e)
            {
                refreshDevices.run();
                m_popDevice.show(m_btnDeviceSelect, 0, m_btnDeviceSelect.getHeight() + 4);

                makeDevicePopupOpaque();
            }
        });
        ActionListener platformListener = new ActionListener()
        {
            public void actionPerformed(ActionEvent e)
            {
                m_comboDeviceCmd.setSelectedIndex(e.getSource() == segIos ? DEVICES_IOS : DEVICES_ANDROID);
                refreshDevices.run();
            }
        };
        segAndroid.addActionListener(platformListener);
        segIos.addActionListener(platformListener);
        btnRefresh.addActionListener(new ActionListener()
        {
            public void actionPerformed(ActionEvent e)
            {
                refreshDevices.run();
            }
        });
        m_lDeviceList.addListSelectionListener(new ListSelectionListener()
        {
            public void valueChanged(ListSelectionEvent e)
            {
                if(e.getValueIsAdjusting()) return;
                updateDeviceButton();
                if(!m_bDeviceAutoSelect && m_lDeviceList.getSelectedValue() != null)
                    m_popDevice.setVisible(false);
            }
        });
        updateDeviceButton();

        FlatUI.button(m_btnRun, true, FlatUI.ICON_PLAY, FlatUI.ICON_NONE);
        FlatUI.button(m_tbtnPause, false, FlatUI.ICON_PAUSE, FlatUI.ICON_NONE);
        FlatUI.button(m_btnStop, false, FlatUI.ICON_STOP, FlatUI.ICON_NONE);
        FlatUI.button(m_btnClear, false, FlatUI.ICON_TRASH, FlatUI.ICON_NONE);

        JPanel toolLeft = makeFlow(FlowLayout.LEFT, 8);
        toolLeft.add(m_btnDeviceSelect);
        toolLeft.add(m_btnRun);
        toolLeft.add(m_tbtnPause);
        toolLeft.add(m_btnStop);
        toolLeft.add(m_btnClear);

        JButton btnOpen = new JButton("Open");
        FlatUI.button(btnOpen, false, FlatUI.ICON_FOLDER, FlatUI.ICON_NONE);
        btnOpen.setToolTipText("Open log file");
        btnOpen.addActionListener(new ActionListener()
        {
            public void actionPerformed(ActionEvent e)
            {
                openFileBrowser();
            }
        });

        m_tbtnBookmark = new JToggleButton("Bookmarks", false);
        FlatUI.button(m_tbtnBookmark, false, FlatUI.ICON_BOOKMARK, FlatUI.ICON_NONE);
        m_tbtnBookmark.setToolTipText("Show / hide the bookmark list.  Double-click a line to bookmark it.");
        m_tbtnBookmark.addActionListener(new ActionListener()
        {
            public void actionPerformed(ActionEvent e)
            {
                setBookmarkPanelVisible(m_tbtnBookmark.isSelected());
            }
        });

        m_tbtnFilter = new JToggleButton("Filters", true);
        m_tbtnSetting = new JToggleButton("", false);
        FlatUI.button(m_tbtnFilter, false, FlatUI.ICON_FUNNEL, FlatUI.ICON_UP);
        FlatUI.button(m_tbtnSetting, false, FlatUI.ICON_DOTS, FlatUI.ICON_NONE);
        m_tbtnFilter.setToolTipText("Show / hide filters");
        m_tbtnSetting.setToolTipText("Settings : path, font, encoding, columns, goto");
        ActionListener panelToggle = new ActionListener()
        {
            public void actionPerformed(ActionEvent e)
            {
                setPanelVisible(m_tbtnFilter.isSelected(), m_tbtnSetting.isSelected());
            }
        };
        m_tbtnFilter.addActionListener(panelToggle);
        m_tbtnSetting.addActionListener(panelToggle);

        JPanel toolRight = makeFlow(FlowLayout.RIGHT, 8);
        toolRight.add(btnOpen);
        toolRight.add(m_tbtnBookmark);
        toolRight.add(m_tbtnFilter);
        toolRight.add(m_tbtnSetting);

        JPanel toolbar = new JPanel(new BorderLayout());
        toolbar.setBackground(FlatUI.BG);
        toolbar.add(toolLeft, BorderLayout.WEST);
        toolbar.add(toolRight, BorderLayout.EAST);
        toolbar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, FlatUI.LINE),
                BorderFactory.createEmptyBorder(7, 4, 7, 4)));

        // 2) 필터 (접이식)
        JPanel jpLevel = makeFlow(FlowLayout.LEFT, 6);
        JCheckBox[] arLevel = getLogLVCheckBoxes();
        for(int nIndex = 0; nIndex < arLevel.length; nIndex++)
        {
            FlatUI.pill(arLevel[nIndex], FlatUI.PILL_GRAY);
            jpLevel.add(arLevel[nIndex]);
        }
        jpLevel.setBorder(BorderFactory.createEmptyBorder(0, -6, 0, 0));

        JPanel filterRow1 = makeRow(
            new Component[] {
                FlatUI.field(FlatUI.ICON_SEARCH, "Find", m_tfFindWord, m_chkEnableFind, "Show lines containing these words.  A|B = OR,  A&B = AND"),
                FlatUI.field(FlatUI.ICON_REMOVE, "Remove", m_tfRemoveWord, m_chkEnableRemove, "Hide lines containing these words.  A|B = OR,  A&B = AND"),
                FlatUI.field(FlatUI.ICON_MARKER, "Highlight", m_tfHighlight, m_chkEnableHighlight, "Highlight words.  A|B") },
            new double[] { 1.0, 1.0, 0.5 });
        JPanel filterRow2 = makeRow(
            new Component[] {
                FlatUI.field(FlatUI.ICON_TAG, "Tag", m_tfShowTag, m_chkEnableShowTag, "Show only these tags.  A|B = OR,  A&B = AND"),
                FlatUI.field(FlatUI.ICON_TAG_OFF, "Tag remove", m_tfRemoveTag, m_chkEnableRemoveTag, "Hide these tags.  A|B = OR,  A&B = AND"),
                FlatUI.field(FlatUI.ICON_NONE, "Pid", m_tfShowPid, m_chkEnableShowPid, null),
                FlatUI.field(FlatUI.ICON_NONE, "Tid", m_tfShowTid, m_chkEnableShowTid, null),
                jpLevel },
            new double[] { 1.0, 1.0, 0.25, 0.25, 0.0 });

        m_jpFilter = new JPanel(new GridLayout(2, 1, 0, 8));
        m_jpFilter.setBackground(FlatUI.BG);
        m_jpFilter.add(filterRow1);
        m_jpFilter.add(filterRow2);
        m_jpFilter.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, FlatUI.LINE),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)));

        // 3) 설정 (접이식, 기본은 접힘) : 자주 바꾸지 않는 항목
        JPanel jpColumn = makeFlow(FlowLayout.LEFT, 6);
        jpColumn.add(FlatUI.subLabel("Columns"));
        JCheckBox[] arColumn = { m_chkClmBookmark, m_chkClmLine, m_chkClmDate, m_chkClmTime, m_chkClmLogLV, m_chkClmPid, m_chkClmThread, m_chkClmTag, m_chkClmMessage };
        for(int nIndex = 0; nIndex < arColumn.length; nIndex++)
        {
            FlatUI.pill(arColumn[nIndex], FlatUI.PILL_GRAY);
            jpColumn.add(arColumn[nIndex]);
        }
        jpColumn.setBorder(BorderFactory.createEmptyBorder(0, -6, 0, 0));

        m_btnSetFont.setText("Apply");
        FlatUI.button(m_btnSetFont, false, FlatUI.ICON_NONE, FlatUI.ICON_NONE);
        m_jcFontType.setPreferredSize(new Dimension(190, m_jcFontType.getPreferredSize().height));
        m_tfFontSize.setHorizontalAlignment(SwingConstants.LEFT);
        m_tfGoto.setHorizontalAlignment(SwingConstants.LEFT);
        JPanel jpFontSize = FlatUI.field(FlatUI.ICON_NONE, "Size", m_tfFontSize, null, "Font size");
        jpFontSize.setPreferredSize(new Dimension(84, 30));
        JPanel jpGoto = FlatUI.field(FlatUI.ICON_NONE, "Goto", m_tfGoto, null, "Go to line number");
        jpGoto.setPreferredSize(new Dimension(120, 30));

        JPanel jpFont = makeFlow(FlowLayout.LEFT, 6);
        jpFont.add(FlatUI.subLabel("Font"));
        jpFont.add(m_jcFontType);
        jpFont.add(jpFontSize);
        jpFont.add(m_btnSetFont);
        jpFont.add(FlatUI.subLabel("  Encode"));
        jpFont.add(m_comboEncode);
        jpFont.setBorder(BorderFactory.createEmptyBorder(0, -6, 0, 0));

        m_jpCmd = makeFlow(FlowLayout.LEFT, 6);
        m_jpCmd.add(FlatUI.subLabel("  Cmd"));
        m_jpCmd.add(m_comboCmd);

        JPanel settingRow1 = makeRow(
            new Component[] {
                FlatUI.field(FlatUI.ICON_FOLDER, "Path", m_tfAdbPath, m_chkEnableAdbPath, "Android(adb) / iOS(idevicesyslog) folder.  Separate multiple paths with ';'"),
                jpFont },
            new double[] { 1.0, 0.0 });
        JPanel settingRow2 = makeRow(
            new Component[] { jpColumn, m_jpCmd, new JLabel(), jpGoto, FlatUI.subLabel(VERSION + " " + MODIFIER) },
            new double[] { 0.0, 0.0, 1.0, 0.0, 0.0 });

        m_jpSetting = new JPanel(new GridLayout(2, 1, 0, 8));
        m_jpSetting.setBackground(FlatUI.BG);
        m_jpSetting.add(settingRow1);
        m_jpSetting.add(settingRow2);
        m_jpSetting.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, FlatUI.LINE),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        m_jpSetting.setVisible(false);

        JPanel jpFold = new JPanel();
        jpFold.setBackground(FlatUI.BG);
        jpFold.setLayout(new javax.swing.BoxLayout(jpFold, javax.swing.BoxLayout.Y_AXIS));
        jpFold.add(m_jpFilter);
        jpFold.add(m_jpSetting);

        JPanel optionMain = new JPanel(new BorderLayout());
        optionMain.setBackground(FlatUI.BG);
        optionMain.add(toolbar, BorderLayout.NORTH);
        optionMain.add(jpFold, BorderLayout.CENTER);

        getContentPane().setBackground(FlatUI.BG);
        updatePanelToggleText();
        return optionMain;
    }

    // 상태줄 : 표시 줄 수 / 전체 줄 수, 진행 상태, 인코딩, 버전
    Component getStatusPanel()
    {
        m_tfStatus = new JTextField("ready");
        m_tfStatus.setEditable(false);
        FlatUI.plainTextField(m_tfStatus);
        m_tfStatus.setFont(FlatUI.uiFont(Font.PLAIN, 12f));
        m_tfStatus.setForeground(FlatUI.TEXT_SUB);

        m_jlCount = FlatUI.subLabel(" ");
        m_jlCount.setFont(FlatUI.uiFont(Font.PLAIN, 12f));
        m_jlInfo = FlatUI.subLabel(" ");
        m_jlInfo.setFont(FlatUI.uiFont(Font.PLAIN, 12f));

        JPanel jpStatus = new JPanel(new BorderLayout(14, 0));
        jpStatus.setBackground(FlatUI.BG);
        jpStatus.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, FlatUI.LINE),
                BorderFactory.createEmptyBorder(5, 12, 5, 12)));
        jpStatus.add(m_jlCount, BorderLayout.WEST);
        jpStatus.add(m_tfStatus, BorderLayout.CENTER);
        jpStatus.add(m_jlInfo, BorderLayout.EAST);

        new javax.swing.Timer(500, new ActionListener()
        {
            public void actionPerformed(ActionEvent e)
            {
                updateStatusInfo();
            }
        }).start();

        return jpStatus;
    }

    void updateStatusInfo()
    {
        if(m_tbLogTable == null || m_jlCount == null) return;

        m_jlCount.setText(String.format("%,d / %,d lines", m_tbLogTable.getRowCount(), m_arLogInfoAll.size()));
        m_jlInfo.setText(m_comboEncode.getSelectedItem() + "    " + VERSION.replace("Version ", "v"));
        updateLatestButton();

        if(m_bookmarkPanel != null)
        {
            m_bookmarkPanel.refresh();
            int nCount = m_bookmarkPanel.getBookmarkCount();
            String strText = "Bookmarks" + (nCount > 0 ? " (" + nCount + ")" : "");
            if(!strText.equals(m_tbtnBookmark.getText()))
            {
                m_tbtnBookmark.setText(strText);
                m_tbtnBookmark.revalidate();
            }
        }
    }

    Component getTabPanel()
    {
        m_tpTab = new JTabbedPane();
        m_tmLogTableModel = new LogFilterTableModel();
        m_tmLogTableModel.setData(m_arLogInfoAll);
        m_tbLogTable = new LogTable(m_tmLogTableModel, this);
        m_iLogParser = new LogCatParser();
        m_tbLogTable.setLogParser(m_iLogParser);

        m_scrollVBar = new JScrollPane(m_tbLogTable);
        m_scrollVBar.setBorder(BorderFactory.createEmptyBorder());
        m_scrollVBar.getViewport().setBackground(FlatUI.BG);

        // 맨 아래 따라가기 : 위로 스크롤하면 멈추고, 맨 아래에 닿으면 다시 따라간다.
        m_scrollVBar.getVerticalScrollBar().addAdjustmentListener(new java.awt.event.AdjustmentListener()
        {
            int m_nLastValue = 0;

            public void adjustmentValueChanged(java.awt.event.AdjustmentEvent e)
            {
                int nValue = e.getValue();
                if(isLogAtBottom())
                    m_bFollowTail = true;
                else if(nValue < m_nLastValue)
                    m_bFollowTail = false;
                m_nLastValue = nValue;
                updateLatestButton();
            }
        });
        // 마지막 줄이 아닌 줄을 눌러 살펴보는 동안에는 따라가지 않는다.
        m_tbLogTable.addMouseListener(new java.awt.event.MouseAdapter()
        {
            public void mousePressed(java.awt.event.MouseEvent e)
            {
                int nRow = m_tbLogTable.rowAtPoint(e.getPoint());
                if(nRow >= 0 && nRow < m_tbLogTable.getRowCount() - 1 && !isLogAtBottom())
                    m_bFollowTail = false;
                updateLatestButton();
            }
        });

        // 표 위, 아래쪽 가운데에 떠 있는 "Latest" 버튼
        m_btnLatest = new JButton("Latest");
        FlatUI.button(m_btnLatest, true, FlatUI.ICON_ARROW_DOWN, FlatUI.ICON_NONE);
        m_btnLatest.setToolTipText("Jump to the newest line and keep following");
        m_btnLatest.setVisible(false);
        m_btnLatest.addActionListener(new ActionListener()
        {
            public void actionPerformed(ActionEvent e)
            {
                jumpToLatest();
            }
        });

        javax.swing.JLayeredPane layered = new javax.swing.JLayeredPane();
        // 표는 전체를 채우고, 버튼은 아래쪽 가운데에 겹쳐 놓는다.
        layered.setLayout(new java.awt.LayoutManager()
        {
            public void addLayoutComponent(String name, Component comp) {}
            public void removeLayoutComponent(Component comp) {}
            public Dimension preferredLayoutSize(Container parent) { return m_scrollVBar.getPreferredSize(); }
            public Dimension minimumLayoutSize(Container parent)   { return new Dimension(100, 60); }

            public void layoutContainer(Container parent)
            {
                m_scrollVBar.setBounds(0, 0, parent.getWidth(), parent.getHeight());
                Dimension size = m_btnLatest.getPreferredSize();
                m_btnLatest.setBounds((parent.getWidth() - size.width) / 2, parent.getHeight() - size.height - 30, size.width, size.height);
            }
        });
        layered.add(m_scrollVBar, javax.swing.JLayeredPane.DEFAULT_LAYER);
        layered.add(m_btnLatest, javax.swing.JLayeredPane.PALETTE_LAYER);
        m_logLayer = layered;

        // (예전의 탭 패널은 화면에 쓰이지 않는다. 여기서 탭에 넣으면 위의 겹침 패널에서 표가 빠져 버린다)

        // 선택 복사 가능 하도록 처리
//        m_tbLogTable.registerKeyboardAction(new CopyAction(), KeyStroke.getKeyStroke(KeyEvent.VK_C, InputEvent.CTRL_DOWN_MASK), JComponent.WHEN_FOCUSED);
//        m_tbLogTable.setCellSelectionEnabled(true);

        return m_logLayer;
    }

    // ---- 맨 아래 따라가기 ----
    volatile boolean          m_bFollowTail = true;
    JButton                   m_btnLatest;
    JComponent                m_logLayer;

    // 로그 표가 맨 아래(마지막 두 줄 이내)까지 스크롤되어 있는지
    boolean isLogAtBottom()
    {
        javax.swing.JScrollBar bar = m_scrollVBar.getVerticalScrollBar();
        return bar.getValue() + bar.getVisibleAmount() >= bar.getMaximum() - m_tbLogTable.getRowHeight() * 2;
    }

    // 실시간 수신 중이고 맨 아래를 따라가지 않을 때만 버튼을 보여준다.
    void updateLatestButton()
    {
        if(m_btnLatest == null) return;
        boolean bShow = !m_bFollowTail && m_btnStop != null && m_btnStop.isEnabled() && m_tbLogTable.getRowCount() > 0 && !isLogAtBottom();
        if(m_btnLatest.isVisible() != bShow)
            m_btnLatest.setVisible(bShow);
    }

    // 가장 최근 줄로 이동하고 다시 따라가기 시작한다.
    void jumpToLatest()
    {
        m_bFollowTail = true;
        int nLast = m_tbLogTable.getRowCount() - 1;
        if(nLast >= 0)
            m_tbLogTable.changeSelection(nLast, 0, false, false);
        javax.swing.JScrollBar bar = m_scrollVBar.getVerticalScrollBar();
        bar.setValue(bar.getMaximum());
        updateLatestButton();
    }

    private static class CopyAction extends AbstractAction {
        private static final long serialVersionUID = 1L;

        /**
         * {@inheritDoc}
         */
        @Override
        public void actionPerformed(ActionEvent e) {
            final JTable tbl = (JTable) e.getSource();
            final int rows[] = tbl.getSelectedRows();
            final int cols[] = tbl.getSelectedColumns();

            String cellValue = "";
            for (int row: rows) {
                for (int col: cols) {
                    cellValue += tbl.getModel().getValueAt(row, col).toString();
                    cellValue += " ";
                }
                cellValue += "\n";
            }

            StringSelection stringSelection = new StringSelection(cellValue);
            Toolkit.getDefaultToolkit().getSystemClipboard().setContents(stringSelection, stringSelection);
        }
    }

    void initValue()
    {
        m_bPauseADB         = false;
        FILE_LOCK           = new Object();
        FILTER_LOCK         = new Object();
        m_nChangedFilter    = STATUS_READY;
        m_nFilterLogLV      = LogInfo.LOG_LV_ALL;

        m_arTagInfo         = new ArrayList<TagInfo>();
        m_arLogInfoAll      = new ArrayList<LogInfo>();
        m_arLogInfoFiltered = new ArrayList<LogInfo>();
        m_hmBookmarkAll     = new HashMap<Integer, Integer>();
        m_hmBookmarkFiltered= new HashMap<Integer, Integer>();
        m_hmErrorAll        = new HashMap<Integer, Integer>();
        m_hmErrorFiltered   = new HashMap<Integer, Integer>();

        m_strLogFileName = makeFilename();
//        m_strProcessCmd     = ANDROID_DEFAULT_CMD + m_strLogFileName;
    }

    void parseFile(final File file)
    {
        if(file == null)
        {
            T.e("file == null");
            return;
        }

        setTitle(file.getPath());
        new Thread(new Runnable()
        {
            public void run()
            {
                FileInputStream fstream = null;
                DataInputStream in = null;
                BufferedReader br = null;
                int nIndex = 1;

                try {
                    fstream = new FileInputStream(file);
                    in = new DataInputStream(fstream);
                    if(m_comboEncode.getSelectedItem().equals("UTF-8"))
                        br = new BufferedReader(new InputStreamReader(in, "UTF-8"));
                    else
                        br = new BufferedReader(new InputStreamReader(in));

                    String strLine;
                    boolean isAndroid = (m_comboDeviceCmd.getSelectedIndex() == DEVICES_ANDROID);

                    setStatus("Parsing");
                    clearData();
                    m_tbLogTable.clearSelection();
					while ((strLine = br.readLine()) != null) {
						if (strLine != null && !"".equals(strLine.trim())) {
							LogInfo logInfo = (isAndroid ? m_iLogParser.parseLog(strLine) : m_iLogParser.parseLogForIos(strLine));
							logInfo.m_strLine = "" + nIndex++;
							addLogInfo(logInfo);
						}
					}
                    runFilter();
                    setStatus("Parse complete");
                } catch(Exception ioe) {
                    T.e(ioe);
                }
                try
                {
                    if(br != null)br.close();
                    if(in != null) in.close();
                    if(fstream != null) fstream.close();
                }
                catch(Exception e)
                {
                    T.e(e);
                }
            }
        }).start();
    }

    void pauseProcess()
    {
        if(m_tbtnPause.isSelected())
        {
            m_bPauseADB = true;
            m_tbtnPause.setText("Resume");
        }
        else
        {
            m_bPauseADB = false;
            m_tbtnPause.setText("Pause");
        }
    }

    void setBookmark(int nLine, String strBookmark)
    {
        LogInfo logInfo = m_arLogInfoAll.get(nLine);
        logInfo.m_strBookmark = strBookmark;
        m_arLogInfoAll.set(nLine, logInfo);
    }

    void setDeviceList()
    {
        m_strSelectedDevice = "";

        DefaultListModel listModel = (DefaultListModel)m_lDeviceList.getModel();
        m_strDeviceError = null;
        try
        {
            listModel.clear();
            String s;
            String strCommand = getAdbPath() + DEVICES_CMD[m_comboDeviceCmd.getSelectedIndex()];
            if(m_comboDeviceCmd.getSelectedIndex() == DEVICES_CUSTOM)
                strCommand = (String)m_comboDeviceCmd.getSelectedItem();
            
            
            
            Process oProcess = Runtime.getRuntime().exec(strCommand);

            // 외부 프로그램 출력 읽기
            BufferedReader stdOut   = new BufferedReader(new InputStreamReader(oProcess.getInputStream()));
            BufferedReader stdError = new BufferedReader(new InputStreamReader(oProcess.getErrorStream()));

        	if (m_comboDeviceCmd.getSelectedIndex() == DEVICES_IOS) {
				while ((s = stdOut.readLine()) != null) {
					listModel.addElement(s);
				}
        	} else {
	            // "표준 출력"과 "표준 에러 출력"을 출력
	            while ((s =   stdOut.readLine()) != null)
	            {
	                // 머리글, 빈 줄, adb 서버 시작 안내("* daemon ...")는 기기가 아니다.
	                if(s.trim().length() > 0 && !s.startsWith("List of devices attached") && !s.startsWith("*"))
	                {
	                    s = s.replace("\t", " ");
	                    s = s.replace("device", "");
	                    listModel.addElement(s);
	                }
	            }
	            while ((s = stdError.readLine()) != null)
	            {
	                listModel.addElement(s);
	            }
        	}

            // 외부 프로그램 반환값 출력 (이 부분은 필수가 아님)
            // 출력은 다 읽었지만 프로세스가 아직 끝나지 않았을 수 있으므로 종료를 기다린다. (exitValue() 는 예외가 나서 목록에 예외 문구가 들어갔다)
            System.out.println("Exit Code: " + oProcess.waitFor());
        }
        catch(Exception e)
        {
            T.e("e = " + e);
            // 예외 문구를 기기 목록에 넣지 않고, 무엇을 고치면 되는지 안내한다.
            String strTool = (m_comboDeviceCmd.getSelectedIndex() == DEVICES_IOS) ? "idevice_id" : "adb";
            if(e instanceof java.io.IOException)
                m_strDeviceError = strTool + " not found. Set its folder in Settings > Path.";
            else
                m_strDeviceError = "Device search failed : " + e.getMessage();
            setStatus(m_strDeviceError);
        }
    }

    public void setFindFocus()
    {
        // 필터 영역이 접혀 있으면 펼친 뒤 포커스를 준다.
        if(m_tbtnFilter != null && !m_tbtnFilter.isSelected())
            m_tbtnFilter.doClick();
        m_tfFindWord.requestFocus();
    }

    void setDnDListener()
    {

        new DropTarget(this, DnDConstants.ACTION_COPY_OR_MOVE, new DropTargetListener()
        {
            public void dropActionChanged(DropTargetDragEvent dtde) {}
            public void dragOver(DropTargetDragEvent dtde)          {}
            public void dragExit(DropTargetEvent dte)               {}
            public void dragEnter(DropTargetDragEvent event)        {}

            public void drop(DropTargetDropEvent event)
            {
                try
                {
                    event.acceptDrop(DnDConstants.ACTION_COPY);
                    Transferable t = event.getTransferable();
                    List<?> list = (List<?>)(t.getTransferData(DataFlavor.javaFileListFlavor));
                    Iterator<?> i = list.iterator();
                    if(i.hasNext())
                    {
                        File file = (File)i.next();
                        setTitle(file.getPath());

                        stopProcess();
                        parseFile(file);
                    }
                }
                catch(Exception e)
                {
                    e.printStackTrace();
                }
            }
        });
    }

    void setLogLV(int nLogLV, boolean bChecked)
    {
        if(bChecked)
            m_nFilterLogLV |= nLogLV;
        else
            m_nFilterLogLV &= ~nLogLV;
        m_nChangedFilter = STATUS_CHANGE;
        runFilter();
    }

    void useFilter(JCheckBox checkBox)
    {
        if(checkBox.equals(m_chkEnableFind))
            m_tbLogTable.setFilterFind(checkBox.isSelected() ? m_tfFindWord.getText() : "");
        if(checkBox.equals(m_chkEnableRemove))
            m_tbLogTable.SetFilterRemove(checkBox.isSelected() ? m_tfRemoveWord.getText() : "");
        if(checkBox.equals(m_chkEnableShowPid))
            m_tbLogTable.SetFilterShowPid(checkBox.isSelected() ? m_tfShowPid.getText() : "");
        if(checkBox.equals(m_chkEnableShowTid))
            m_tbLogTable.SetFilterShowTid(checkBox.isSelected() ? m_tfShowTid.getText() : "");
        if(checkBox.equals(m_chkEnableShowTag))
            m_tbLogTable.SetFilterShowTag(checkBox.isSelected() ? m_tfShowTag.getText() : "");
        if(checkBox.equals(m_chkEnableRemoveTag))
            m_tbLogTable.SetFilterRemoveTag(checkBox.isSelected() ? m_tfRemoveTag.getText() : "");
        if(checkBox.equals(m_chkEnableHighlight))
            m_tbLogTable.SetHighlight(checkBox.isSelected() ? m_tfHighlight.getText() : "");
        if(checkBox.equals(m_chkEnableAdbPath))
            m_tbLogTable.SetAdbPath(checkBox.isSelected() ? m_tfAdbPath.getText() : "");
        m_nChangedFilter = STATUS_CHANGE;
        runFilter();
    }

    void setProcessBtn(boolean bStart)
    {
        if(bStart)
        {
            m_btnRun.setEnabled(false);
            m_btnStop.setEnabled(true);
            m_btnClear.setEnabled(true);
            m_tbtnPause.setEnabled(true);
        }
        else
        {
            m_btnRun.setEnabled(true);
            m_btnStop.setEnabled(false);
            m_btnClear.setEnabled(false);
            m_tbtnPause.setEnabled(false);
            m_tbtnPause.setSelected(false);
            m_tbtnPause.setText("Pause");
        }
    }

    String getProcessCmd() {
        String cmdFirst = null;

        if (m_comboDeviceCmd.getSelectedIndex() == DEVICES_IOS) {
        	if (m_strSelectedDevice != null && m_strSelectedDevice.length() > 0) {
        		boolean isNetwork = m_strSelectedDevice.contains("(Network)");
        		String selectedDevice = m_strSelectedDevice.replace(" (Network)", "");
        		selectedDevice = m_strSelectedDevice.replace(" (USB)", "");
        		
    			cmdFirst = getAdbPath() + "idevicesyslog" + (isNetwork ? " -n -u " : " -u ") + selectedDevice;

	        	return cmdFirst;
        	}
        } else {
            if (m_lDeviceList.getSelectedIndex() < 0) {
                cmdFirst = getAdbPath() + ANDROID_DEFAULT_CMD_FIRST;
                return cmdFirst + m_comboCmd.getSelectedItem();
            } else {
                cmdFirst = getAdbPath() + ANDROID_SELECTED_CMD_FIRST;
                return cmdFirst + m_strSelectedDevice + m_comboCmd.getSelectedItem();
            }
        }
        
        return "";
    }

    void setProcessCmd(int nType, String strSelectedDevice)
    {
//        m_comboCmd.removeAllItems();

        m_strLogFileName = makeFilename();
//        if(strSelectedDevice != null)
//        {
//            strSelectedDevice = strSelectedDevice.replace("\t", " ").replace("device", "").replace("offline", "");
//            T.d("strSelectedDevice = " + strSelectedDevice);
//        }

        if(nType == DEVICES_ANDROID)
        {
            if(strSelectedDevice != null && strSelectedDevice.length() > 0)
            {
//                m_comboCmd.addItem(ANDROID_SELECTED_CMD_FIRST + strSelectedDevice + ANDROID_SELECTED_CMD_LAST);
//                m_strProcessCmd = ANDROID_SELECTED_CMD_FIRST + strSelectedDevice + ANDROID_SELECTED_CMD_LAST;
            }
            else
            {
//                m_comboCmd.addItem(ANDROID_DEFAULT_CMD);
//                m_strProcessCmd = ANDROID_DEFAULT_CMD;
            }
        }
        else if(nType == DEVICES_IOS)
        {
            if(strSelectedDevice != null && strSelectedDevice.length() > 0)
            {
//                m_comboCmd.addItem(ANDROID_SELECTED_CMD_FIRST + strSelectedDevice + ANDROID_SELECTED_CMD_LAST);
//                m_strProcessCmd = IOS_SELECTED_CMD_FIRST + strSelectedDevice + IOS_SELECTED_CMD_LAST;
            }
          else
          {
//              m_comboCmd.addItem(IOS_DEFAULT_CMD);
//              m_strProcessCmd = IOS_DEFAULT_CMD;
          }
        }
        else
        {
//            m_comboCmd.addItem(ANDROID_DEFAULT_CMD);
        }
    }

    void setStatus(String strText)
    {
        m_tfStatus.setText(strText);
    }

    public void setTitle(String strTitle)
    {
        super.setTitle(strTitle);
    }

    void stopProcess()
    {
        setProcessBtn(false);
        if(m_Process != null) m_Process.destroy();
        if(m_thProcess != null) m_thProcess.interrupt();
        if(m_thWatchFile != null) m_thWatchFile.interrupt();
        m_Process = null;
        m_thProcess = null;
        m_thWatchFile = null;
        m_bPauseADB = false;
    }

    void startFileParse()
    {
        m_thWatchFile = new Thread(new Runnable()
        {
            public void run()
            {
                FileInputStream fstream = null;
                DataInputStream in = null;
                BufferedReader br = null;

                try {
                    fstream = new FileInputStream(m_strLogFileName);
                    in = new DataInputStream(fstream);
                    if(m_comboEncode.getSelectedItem().equals("UTF-8"))
                        br = new BufferedReader(new InputStreamReader(in, "UTF-8"));
                    else
                        br = new BufferedReader(new InputStreamReader(in));

                    String strLine;

                    setTitle(m_strLogFileName);

                    m_arLogInfoAll.clear();
                    m_arTagInfo.clear();

                    boolean bEndLine;
                    int nSelectedIndex;
                    int nAddCount;
                    int nPreRowCount = 0;
                    int nEndLine;

                    while(true)
                    {
                        Thread.sleep(50);

                        if(m_nChangedFilter == STATUS_CHANGE || m_nChangedFilter == STATUS_PARSING)
                            continue;
                        if(m_bPauseADB) continue;

                        bEndLine = false;
                        nSelectedIndex = m_tbLogTable.getSelectedRow();
                        nPreRowCount = m_tbLogTable.getRowCount();
                        nAddCount = 0;

                        // 맨 아래를 따라가는 중이면 새 줄이 올 때마다 끝으로 이동한다.
                        // (예전에는 마지막 줄이 "선택"되어 있을 때만 따라가서, 스크롤만 내려서는 갱신이 따라오지 않았다)
                        bEndLine = m_bFollowTail;

                        synchronized(FILE_LOCK)
                        {
                            int nLine = m_arLogInfoAll.size() + 1;
                            boolean isAndroid = (m_comboDeviceCmd.getSelectedIndex() == DEVICES_ANDROID);
                            
                            while (!m_bPauseADB && (strLine = br.readLine()) != null)
                            {
                                if(strLine != null && !"".equals(strLine.trim()))
                                {
                                    LogInfo logInfo = (isAndroid ? m_iLogParser.parseLog(strLine) : m_iLogParser.parseLogForIos(strLine, true/*isRealTime*/));
                                    logInfo.m_strLine = "" + nLine++;
                                    addLogInfo(logInfo);
                                    nAddCount++;
                                }
                            }
                        }
                        if(nAddCount == 0) continue;

                        synchronized(FILTER_LOCK)
                        {
                            if(m_bUserFilter == false)
                            {
                                m_tmLogTableModel.setData(m_arLogInfoAll);
                                m_ipIndicator.setData(m_arLogInfoAll, m_hmBookmarkAll, m_hmErrorAll);
                            }
                            else
                            {
                                m_tmLogTableModel.setData(m_arLogInfoFiltered);
                                m_ipIndicator.setData(m_arLogInfoFiltered, m_hmBookmarkFiltered, m_hmErrorFiltered);
                            }

                            nEndLine = m_tmLogTableModel.getRowCount();
                            if(nPreRowCount != nEndLine)
                            {
                                if(bEndLine)
                                    updateTable(nEndLine - 1, true);
                                else
                                    updateTable(nSelectedIndex, false);
                            }
                        }
                    }
                } catch(Exception e) {
                    T.e(e);
                    e.printStackTrace();
                }
                
                try
                {
                    if(br != null)br.close();
                    if(in != null) in.close();
                    if(fstream != null) fstream.close();
                    
                    File file = new File(m_strLogFileName);
                    if (file.length() == 0) {
                    	file.delete();
                    }
                }
                catch(Exception e)
                {
                    T.e(e);
                }
                System.out.println("End m_thWatchFile thread");
//                setTitle(LOGFILTER + " " + VERSION);
            }
        });
        m_thWatchFile.start();
    }

    void runFilter()
    {
        checkUseFilter();
        while(m_nChangedFilter == STATUS_PARSING)
            try
            {
                Thread.sleep(100);
            }
            catch(Exception e)
            {
                e.printStackTrace();
            }
        synchronized(FILTER_LOCK)
        {
            FILTER_LOCK.notify();
        }
    }

    void startFilterParse()
    {
        m_thFilterParse = new Thread(new Runnable()
        {
            public void run()
            {
                try {
                    while(true)
                    {
                        synchronized(FILTER_LOCK)
                        {
                            m_nChangedFilter = STATUS_READY;
                            FILTER_LOCK.wait();

                            m_nChangedFilter = STATUS_PARSING;

                            m_arLogInfoFiltered.clear();
                            m_hmBookmarkFiltered.clear();
                            m_hmErrorFiltered.clear();
                            m_tbLogTable.clearSelection();

                            if(m_bUserFilter == false)
                            {
                                m_tmLogTableModel.setData(m_arLogInfoAll);
                                m_ipIndicator.setData(m_arLogInfoAll, m_hmBookmarkAll, m_hmErrorAll);
                                updateTable(m_arLogInfoAll.size() - 1, true);
                                m_nChangedFilter = STATUS_READY;
                                continue;
                            }
                            m_tmLogTableModel.setData(m_arLogInfoFiltered);
                            m_ipIndicator.setData(m_arLogInfoFiltered, m_hmBookmarkFiltered, m_hmErrorFiltered);
    //                        updateTable(-1);
                            setStatus("Parsing");

                            int nRowCount = m_arLogInfoAll.size();
                            LogInfo logInfo;
                            boolean bAddFilteredArray;

                            for(int nIndex = 0; nIndex < nRowCount; nIndex++)
                            {
                                if(nIndex % 10000 == 0)
                                    Thread.sleep(1);
                                if(m_nChangedFilter == STATUS_CHANGE)
                                {
//                                    T.d("m_nChangedFilter == STATUS_CHANGE");
                                    break;
                                }
                                logInfo = m_arLogInfoAll.get(nIndex);

                                if(m_ipIndicator.m_chBookmark.isSelected() || m_ipIndicator.m_chError.isSelected())
                                {
                                    bAddFilteredArray = false;
                                    if(logInfo.m_bMarked && m_ipIndicator.m_chBookmark.isSelected())
                                    {
                                        bAddFilteredArray = true;
                                        m_hmBookmarkFiltered.put(Integer.parseInt(logInfo.m_strLine) - 1, m_arLogInfoFiltered.size());
                                        if(logInfo.m_strLogLV.equals("E") || logInfo.m_strLogLV.equals("ERROR"))
                                            m_hmErrorFiltered.put(Integer.parseInt(logInfo.m_strLine) - 1, m_arLogInfoFiltered.size());
                                    }
                                    if((logInfo.m_strLogLV.equals("E") || logInfo.m_strLogLV.equals("ERROR")) && m_ipIndicator.m_chError.isSelected())
                                    {
                                        bAddFilteredArray = true;
                                        m_hmErrorFiltered.put(Integer.parseInt(logInfo.m_strLine) - 1, m_arLogInfoFiltered.size());
                                        if(logInfo.m_bMarked)
                                            m_hmBookmarkFiltered.put(Integer.parseInt(logInfo.m_strLine) - 1, m_arLogInfoFiltered.size());
                                    }

                                    if(bAddFilteredArray) m_arLogInfoFiltered.add(logInfo);
                                }
                                else if(checkLogLVFilter(logInfo)
                                    && checkPidFilter(logInfo)
                                    && checkTidFilter(logInfo)
                                    && checkShowTagFilter(logInfo)
                                    && checkRemoveTagFilter(logInfo)
                                    && checkFindFilter(logInfo)
                                    && checkRemoveFilter(logInfo))
                                {
                                    m_arLogInfoFiltered.add(logInfo);
                                    if(logInfo.m_bMarked)
                                        m_hmBookmarkFiltered.put(Integer.parseInt(logInfo.m_strLine) - 1, m_arLogInfoFiltered.size());
                                    if(logInfo.m_strLogLV.equals("E") || logInfo.m_strLogLV.equals("ERROR"))
                                        m_hmErrorFiltered.put(Integer.parseInt(logInfo.m_strLine) - 1, m_arLogInfoFiltered.size());
                                }
                            }
                            if(m_nChangedFilter == STATUS_PARSING)
                            {
                                m_nChangedFilter = STATUS_READY;
                                m_tmLogTableModel.setData(m_arLogInfoFiltered);
                                m_ipIndicator.setData(m_arLogInfoFiltered, m_hmBookmarkFiltered, m_hmErrorFiltered);
                                updateTable(m_arLogInfoFiltered.size() - 1, true);
                                setStatus("Complete");
                            }
                        }
                    }
                } catch(Exception e) {
                    T.e(e);
                    e.printStackTrace();
                }
                System.out.println("End m_thFilterParse thread");
            }
        });
        m_thFilterParse.start();
    }

    void startProcess()
    {
    	if (m_strSelectedDevice == null)
    		return;
    	
        clearData();
        m_tbLogTable.clearSelection();
        m_bFollowTail = true;   // 새로 받기 시작하면 맨 아래를 따라간다.
        m_thProcess = new Thread(new Runnable()
        {
            public void run()
            {
                try
                {
                    String s;
                    m_Process = null;
                    setProcessCmd(m_comboDeviceCmd.getSelectedIndex(), m_strSelectedDevice);

                    T.d("getProcessCmd() = " + getProcessCmd());
                    m_Process = Runtime.getRuntime().exec(getProcessCmd());
                    BufferedReader stdOut   = new BufferedReader(new InputStreamReader(m_Process.getInputStream(), "UTF-8"));

//                    BufferedWriter fileOut = new BufferedWriter(new FileWriter(m_strLogFileName));
                    Writer fileOut = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(m_strLogFileName), "UTF-8"));

                    startFileParse();

                    while ((s =   stdOut.readLine()) != null)
                    {
                        if(s != null && !"".equals(s.trim()))
                        {
                            synchronized(FILE_LOCK)
                            {
                                fileOut.write(s);
                                fileOut.write("\r\n");
//                                fileOut.newLine();
                                fileOut.flush();
                            }
                        }
                    }
                    fileOut.close();
//                    T.d("Exit Code: " + m_Process.exitValue());
                }
                catch(Exception e)
                {
                    T.e("e = " + e);
                }
                stopProcess();
            }
        });
        m_thProcess.start();
        setProcessBtn(true);
    }

    boolean checkLogLVFilter(LogInfo logInfo)
    {
        if(m_nFilterLogLV == LogInfo.LOG_LV_ALL)
            return true;

        return (m_nFilterLogLV & getFilterLogLV(logInfo.m_strLogLV)) != 0;
    }

    /**
     * 로그의 레벨 문자열을 Log filter 체크박스(LOG_LV_xxx)에 대응시킨다.
     * iOS 는 Notice / Error / Fault 뿐이므로 색상 기준과 동일하게
     *   Notice(기본) -> Info, Error(오류) -> Error, Fault(결함) -> Warn 으로 처리한다.
     */
    static int getFilterLogLV(String strLogLV)
    {
        if(strLogLV == null) return 0;

        if(strLogLV.equals("V") || strLogLV.equals("VERBOSE"))
            return LogInfo.LOG_LV_VERBOSE;
        if(strLogLV.equals("D") || strLogLV.equals("DEBUG"))
            return LogInfo.LOG_LV_DEBUG;
        if(strLogLV.equals("I") || strLogLV.equals("INFO") || strLogLV.equalsIgnoreCase("Notice") || strLogLV.equals("기본"))
            return LogInfo.LOG_LV_INFO;
        if(strLogLV.equals("W") || strLogLV.equals("WARN") || strLogLV.equalsIgnoreCase("Fault") || strLogLV.equals("결함"))
            return LogInfo.LOG_LV_WARN;
        if(strLogLV.equals("E") || strLogLV.equalsIgnoreCase("ERROR") || strLogLV.equals("오류"))
            return LogInfo.LOG_LV_ERROR;
        if(strLogLV.equals("F") || strLogLV.equals("FATAL"))
            return LogInfo.LOG_LV_FATAL;

        return 0;
    }

    /**
     * '|' 는 OR, '&' 는 AND 로 처리한다. (AND 가 OR 보다 우선)
     * 예) "A&B|C" : (A 와 B 를 모두 포함) 또는 (C 를 포함)
     */
    static boolean matchFilter(String strFilter, String strTarget)
    {
        String strLower = strTarget.toLowerCase();
        StringTokenizer stkOr = new StringTokenizer(strFilter, "|", false);

        while(stkOr.hasMoreElements())
        {
            StringTokenizer stkAnd = new StringTokenizer(stkOr.nextToken(), "&", false);
            boolean bMatch = stkAnd.hasMoreElements();

            while(bMatch && stkAnd.hasMoreElements())
            {
                if(!strLower.contains(stkAnd.nextToken().toLowerCase()))
                    bMatch = false;
            }

            if(bMatch) return true;
        }

        return false;
    }

    boolean checkPidFilter(LogInfo logInfo)
    {
        if(m_tbLogTable.GetFilterShowPid().length() <= 0) return true;

        return matchFilter(m_tbLogTable.GetFilterShowPid(), logInfo.m_strPid);
    }

    boolean checkTidFilter(LogInfo logInfo)
    {
        if(m_tbLogTable.GetFilterShowTid().length() <= 0) return true;

        return matchFilter(m_tbLogTable.GetFilterShowTid(), logInfo.m_strThread);
    }

    boolean checkFindFilter(LogInfo logInfo)
    {
        if(m_tbLogTable.GetFilterFind().length() <= 0) return true;

        return matchFilter(m_tbLogTable.GetFilterFind(), logInfo.m_strMessage);
    }

    boolean checkRemoveFilter(LogInfo logInfo)
    {
        if(m_tbLogTable.GetFilterRemove().length() <= 0) return true;

        return !matchFilter(m_tbLogTable.GetFilterRemove(), logInfo.m_strMessage);
    }

    boolean checkShowTagFilter(LogInfo logInfo)
    {
        if(m_tbLogTable.GetFilterShowTag().length() <= 0) return true;

        return matchFilter(m_tbLogTable.GetFilterShowTag(), logInfo.m_strTag);
    }

    boolean checkRemoveTagFilter(LogInfo logInfo)
    {
        if(m_tbLogTable.GetFilterRemoveTag().length() <= 0) return true;

        return !matchFilter(m_tbLogTable.GetFilterRemoveTag(), logInfo.m_strTag);
    }

    boolean checkUseFilter()
    {
        if(!m_ipIndicator.m_chBookmark.isSelected()
            && !m_ipIndicator.m_chError.isSelected()
            && checkLogLVFilter(new LogInfo())
            && (m_tbLogTable.GetFilterShowPid().length() == 0   || !m_chkEnableShowPid.isSelected())
            && (m_tbLogTable.GetFilterShowTid().length() == 0   || !m_chkEnableShowTid.isSelected())
            && (m_tbLogTable.GetFilterShowTag().length() == 0   || !m_chkEnableShowTag.isSelected())
            && (m_tbLogTable.GetFilterRemoveTag().length() == 0 || !m_chkEnableRemoveTag.isSelected())
            && (m_tbLogTable.GetFilterFind().length() == 0      || !m_chkEnableFind.isSelected())
            && (m_tbLogTable.GetFilterRemove().length() == 0    || !m_chkEnableRemove.isSelected()))
        {
            m_bUserFilter = false;
        }
        else m_bUserFilter = true;
        return m_bUserFilter;
    }

    ActionListener m_alButtonListener = new ActionListener()
    {
        public void actionPerformed(ActionEvent e)
        {
            if(e.getSource().equals(m_btnDevice)) {
        		setDeviceList();
            }
            else if(e.getSource().equals(m_btnSetFont))
            {
                m_tbLogTable.setFontSize(Integer.parseInt(m_tfFontSize.getText()));
                updateTable(-1, false);
            }
            else if(e.getSource().equals(m_btnRun))
            {
                if(!ensureDeviceSelected()) return;

                clearData();
                updateTable(-1, false);
            	
                startProcess();
            }
            else if(e.getSource().equals(m_btnStop))
            {
                stopProcess();
            }
            else if(e.getSource().equals(m_btnClear))
            {
                boolean bBackup = m_bPauseADB;
                m_bPauseADB = true;
                clearData();
                updateTable(-1, false);
                m_bPauseADB = bBackup;
            }
            else if(e.getSource().equals(m_tbtnPause))
                pauseProcess();
            else if(e.getSource().equals(m_jcFontType))
            {
                T.d("font = " + m_tbLogTable.getFont());
                
                m_tbLogTable.setFont(new Font((String)m_jcFontType.getSelectedItem(), Font.PLAIN, 12));
                m_tbLogTable.setFontSize(Integer.parseInt(m_tfFontSize.getText()));
            }
        }
    };

    public void notiEvent(EventParam param)
    {
        switch(param.nEventId)
        {
            case EVENT_CLICK_BOOKMARK:
            case EVENT_CLICK_ERROR:
                m_nChangedFilter = STATUS_CHANGE;
                runFilter();
                break;
            case EVENT_CHANGE_FILTER_SHOW_TAG:
                m_tfShowTag.setText(m_tbLogTable.GetFilterShowTag());
                break;
            case EVENT_CHANGE_FILTER_REMOVE_TAG:
                m_tfRemoveTag.setText(m_tbLogTable.GetFilterRemoveTag());
                break;
        }
    }

    void updateTable(int nRow, boolean bMove)
    {
        m_tmLogTableModel.fireTableRowsUpdated(0, m_tmLogTableModel.getRowCount() - 1);
        m_scrollVBar.validate();
//        if(nRow >= 0)
//            m_tbLogTable.changeSelection(nRow, 0, false, false);
        m_tbLogTable.invalidate();
        m_tbLogTable.repaint();
        if(nRow >= 0)
            m_tbLogTable.changeSelection(nRow, 0, false, false, bMove);
    }

    DocumentListener m_dlFilterListener = new DocumentListener()
    {
        public void changedUpdate(DocumentEvent arg0)
        {
            try
            {
                if(arg0.getDocument().equals(m_tfFindWord.getDocument()) && m_chkEnableFind.isSelected())
                    m_tbLogTable.setFilterFind(arg0.getDocument().getText(0, arg0.getDocument().getLength()));
                else if(arg0.getDocument().equals(m_tfRemoveWord.getDocument()) && m_chkEnableRemove.isSelected())
                    m_tbLogTable.SetFilterRemove(arg0.getDocument().getText(0, arg0.getDocument().getLength()));
                else if(arg0.getDocument().equals(m_tfShowPid.getDocument()) && m_chkEnableShowPid.isSelected())
                    m_tbLogTable.SetFilterShowPid(arg0.getDocument().getText(0, arg0.getDocument().getLength()));
                else if(arg0.getDocument().equals(m_tfShowTid.getDocument()) && m_chkEnableShowTid.isSelected())
                    m_tbLogTable.SetFilterShowTid(arg0.getDocument().getText(0, arg0.getDocument().getLength()));
                else if(arg0.getDocument().equals(m_tfShowTag.getDocument()) && m_chkEnableShowTag.isSelected())
                    m_tbLogTable.SetFilterShowTag(arg0.getDocument().getText(0, arg0.getDocument().getLength()));
                else if(arg0.getDocument().equals(m_tfRemoveTag.getDocument()) && m_chkEnableRemoveTag.isSelected())
                    m_tbLogTable.SetFilterRemoveTag(arg0.getDocument().getText(0, arg0.getDocument().getLength()));
                else if(arg0.getDocument().equals(m_tfHighlight.getDocument()) && m_chkEnableHighlight.isSelected())
					m_tbLogTable.SetHighlight(arg0.getDocument().getText(0, arg0.getDocument().getLength()));
                else if(arg0.getDocument().equals(m_tfAdbPath.getDocument()) && m_chkEnableAdbPath.isSelected())
                    m_tbLogTable.SetAdbPath(arg0.getDocument().getText(0, arg0.getDocument().getLength()));
                m_nChangedFilter = STATUS_CHANGE;
                runFilter();
            }
            catch(Exception e)
            {
                T.e(e);
            }
        }

        public void insertUpdate(DocumentEvent arg0)
        {
            try
            {
                if(arg0.getDocument().equals(m_tfFindWord.getDocument()) && m_chkEnableFind.isSelected())
                    m_tbLogTable.setFilterFind(arg0.getDocument().getText(0, arg0.getDocument().getLength()));
                else if(arg0.getDocument().equals(m_tfRemoveWord.getDocument()) && m_chkEnableRemove.isSelected())
                    m_tbLogTable.SetFilterRemove(arg0.getDocument().getText(0, arg0.getDocument().getLength()));
                else if(arg0.getDocument().equals(m_tfShowPid.getDocument()) && m_chkEnableShowPid.isSelected())
                    m_tbLogTable.SetFilterShowPid(arg0.getDocument().getText(0, arg0.getDocument().getLength()));
                else if(arg0.getDocument().equals(m_tfShowTid.getDocument()) && m_chkEnableShowTid.isSelected())
                    m_tbLogTable.SetFilterShowTid(arg0.getDocument().getText(0, arg0.getDocument().getLength()));
                else if(arg0.getDocument().equals(m_tfShowTag.getDocument()) && m_chkEnableShowTag.isSelected())
                    m_tbLogTable.SetFilterShowTag(arg0.getDocument().getText(0, arg0.getDocument().getLength()));
                else if(arg0.getDocument().equals(m_tfRemoveTag.getDocument()) && m_chkEnableRemoveTag.isSelected())
                    m_tbLogTable.SetFilterRemoveTag(arg0.getDocument().getText(0, arg0.getDocument().getLength()));
                else if(arg0.getDocument().equals(m_tfHighlight.getDocument()) && m_chkEnableHighlight.isSelected())
                    m_tbLogTable.SetHighlight(arg0.getDocument().getText(0, arg0.getDocument().getLength()));
                else if(arg0.getDocument().equals(m_tfAdbPath.getDocument()) && m_chkEnableAdbPath.isSelected())
                    m_tbLogTable.SetAdbPath(arg0.getDocument().getText(0, arg0.getDocument().getLength()));
                m_nChangedFilter = STATUS_CHANGE;
                runFilter();
            }
            catch(Exception e)
            {
                T.e(e);
            }
        }

        public void removeUpdate(DocumentEvent arg0)
        {
            try
            {
                if(arg0.getDocument().equals(m_tfFindWord.getDocument()) && m_chkEnableFind.isSelected())
                    m_tbLogTable.setFilterFind(arg0.getDocument().getText(0, arg0.getDocument().getLength()));
                else if(arg0.getDocument().equals(m_tfRemoveWord.getDocument()) && m_chkEnableRemove.isSelected())
                    m_tbLogTable.SetFilterRemove(arg0.getDocument().getText(0, arg0.getDocument().getLength()));
                else if(arg0.getDocument().equals(m_tfShowPid.getDocument()) && m_chkEnableShowPid.isSelected())
                    m_tbLogTable.SetFilterShowPid(arg0.getDocument().getText(0, arg0.getDocument().getLength()));
                else if(arg0.getDocument().equals(m_tfShowTid.getDocument()) && m_chkEnableShowTid.isSelected())
                    m_tbLogTable.SetFilterShowTid(arg0.getDocument().getText(0, arg0.getDocument().getLength()));
                else if(arg0.getDocument().equals(m_tfShowTag.getDocument()) && m_chkEnableShowTag.isSelected())
                    m_tbLogTable.SetFilterShowTag(arg0.getDocument().getText(0, arg0.getDocument().getLength()));
                else if(arg0.getDocument().equals(m_tfRemoveTag.getDocument()) && m_chkEnableRemoveTag.isSelected())
                    m_tbLogTable.SetFilterRemoveTag(arg0.getDocument().getText(0, arg0.getDocument().getLength()));
                else if(arg0.getDocument().equals(m_tfHighlight.getDocument()) && m_chkEnableHighlight.isSelected())
                    m_tbLogTable.SetHighlight(arg0.getDocument().getText(0, arg0.getDocument().getLength()));
                else if(arg0.getDocument().equals(m_tfAdbPath.getDocument()) && m_chkEnableAdbPath.isSelected())
                    m_tbLogTable.SetAdbPath(arg0.getDocument().getText(0, arg0.getDocument().getLength()));
                m_nChangedFilter = STATUS_CHANGE;
                runFilter();
            }
            catch(Exception e)
            {
                T.e(e);
            }
        }
    };

    ItemListener m_itemListener = new ItemListener() {
        public void itemStateChanged(ItemEvent itemEvent) {
            JCheckBox check = (JCheckBox)itemEvent.getSource();

            if(check.equals(m_chkVerbose))
                setLogLV(LogInfo.LOG_LV_VERBOSE, check.isSelected());
            else if(check.equals(m_chkDebug))
                setLogLV(LogInfo.LOG_LV_DEBUG, check.isSelected());
            else if(check.equals(m_chkInfo))
                setLogLV(LogInfo.LOG_LV_INFO, check.isSelected());
            else if(check.equals(m_chkWarn))
                setLogLV(LogInfo.LOG_LV_WARN, check.isSelected());
            else if(check.equals(m_chkError))
                setLogLV(LogInfo.LOG_LV_ERROR, check.isSelected());
            else if(check.equals(m_chkFatal))
                setLogLV(LogInfo.LOG_LV_FATAL, check.isSelected());
            else if(check.equals(m_chkClmBookmark))
                m_tbLogTable.showColumn(LogFilterTableModel.COMUMN_BOOKMARK, check.isSelected());
            else if(check.equals(m_chkClmLine))
                m_tbLogTable.showColumn(LogFilterTableModel.COMUMN_LINE, check.isSelected());
            else if(check.equals(m_chkClmDate))
                m_tbLogTable.showColumn(LogFilterTableModel.COMUMN_DATE, check.isSelected());
            else if(check.equals(m_chkClmTime))
                m_tbLogTable.showColumn(LogFilterTableModel.COMUMN_TIME, check.isSelected());
            else if(check.equals(m_chkClmLogLV))
                m_tbLogTable.showColumn(LogFilterTableModel.COMUMN_LOGLV, check.isSelected());
            else if(check.equals(m_chkClmPid))
                m_tbLogTable.showColumn(LogFilterTableModel.COMUMN_PID, check.isSelected());
            else if(check.equals(m_chkClmThread))
                m_tbLogTable.showColumn(LogFilterTableModel.COMUMN_THREAD, check.isSelected());
            else if(check.equals(m_chkClmTag))
                m_tbLogTable.showColumn(LogFilterTableModel.COMUMN_TAG, check.isSelected());
            else if(check.equals(m_chkClmMessage))
                m_tbLogTable.showColumn(LogFilterTableModel.COMUMN_MESSAGE, check.isSelected());
            else if(check.equals(m_chkEnableFind)
                    || check.equals(m_chkEnableRemove)
                    || check.equals(m_chkEnableShowPid)
                    || check.equals(m_chkEnableShowTid)
                    || check.equals(m_chkEnableShowTag)
                    || check.equals(m_chkEnableRemoveTag)
                    || check.equals(m_chkEnableHighlight)
                    || check.equals(m_chkEnableAdbPath))
                useFilter(check);
        }
    };
    
    public void openFileBrowser()
    {
        FileDialog fd = new FileDialog(this, "File open", FileDialog.LOAD); 
//        fd.setDirectory( m_strLastDir );
        fd.setVisible( true );
        if (fd.getFile() != null)
        {
            parseFile(new File(fd.getDirectory() + fd.getFile()));
            m_recentMenu.addEntry( fd.getDirectory() + fd.getFile() );
        }

        //In response to a button click:
//        final JFileChooser fc = new JFileChooser(m_strLastDir);
//        int returnVal = fc.showOpenDialog(this);
//        if (returnVal == JFileChooser.APPROVE_OPTION)
//        {
//            File file = fc.getSelectedFile();
//            m_strLastDir = fc.getCurrentDirectory().getAbsolutePath();
//            T.d("file = " + file.getAbsolutePath());
//            parseFile(file);
//            m_recentMenu.addEntry( file.getAbsolutePath() );
//        }
    }
    
    public String getAdbPath() {
        boolean isIos = (m_comboDeviceCmd != null && m_comboDeviceCmd.getSelectedIndex() == DEVICES_IOS);
        String fileName = isIos ? "idevicesyslog" : "adb";
        String adbPath = null;

        // 1) Settings 의 Path 에 적힌 폴더들 (구분자 ';')
        if (m_chkEnableAdbPath.isSelected() && this.m_tfAdbPath.getText().length() > 0) {
            String paths[] = this.m_tfAdbPath.getText().split(";");
            for (String path: paths) {
                if (path.trim().length() > 0 && isFileExists(path.trim() + "/" + fileName)) {
                    adbPath = path.trim();
                    break;
                }
            }

            // 2) 거기에 없으면 흔히 설치되는 위치에서 찾는다. (다른 PC 의 경로가 저장되어 있는 경우 등)
            if (adbPath == null)
                adbPath = findToolFolder(fileName);
            if (adbPath == null)
                adbPath = paths[0].trim();   // 끝내 없으면 예전처럼 첫 번째 경로를 쓴다.

            return (adbPath + (adbPath.endsWith("\\") || adbPath.endsWith("/") ? "" : "/"));
        }

        // Path 를 쓰지 않는 설정이면 PATH 환경 변수에 맡기되, 찾을 수 있으면 찾아 준다.
        adbPath = findToolFolder(fileName);
        return adbPath == null ? "" : adbPath + "/";
    }

    // adb / idevicesyslog 가 들어 있는 폴더를 흔한 설치 위치에서 찾는다. 없으면 null
    static String findToolFolder(String fileName) {
        ArrayList<String> candidates = new ArrayList<String>();
        String home = System.getProperty("user.home", "");
        String[] sdkEnv = { System.getenv("ANDROID_HOME"), System.getenv("ANDROID_SDK_ROOT") };
        for (String sdk: sdkEnv) {
            if (sdk != null && sdk.length() > 0)
                candidates.add(sdk + "/platform-tools");
        }
        candidates.add(home + "/Library/Android/sdk/platform-tools");
        candidates.add(home + "/Android/Sdk/platform-tools");
        candidates.add("/opt/homebrew/bin");
        candidates.add("/usr/local/bin");
        String envPath = System.getenv("PATH");
        if (envPath != null) {
            for (String path: envPath.split(File.pathSeparator))
                candidates.add(path);
        }

        for (String path: candidates) {
            if (path.length() > 0 && (isFileExists(path + "/" + fileName) || isFileExists(path + "/" + fileName + ".exe")))
                return path;
        }
        return null;
    }
    
    public static boolean isFileExists(String filePath) {
        File file = new File(filePath);
        return file.exists();
    }
}

