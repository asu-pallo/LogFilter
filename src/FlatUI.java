import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;

import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.ButtonModel;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.table.DefaultTableCellRenderer;

/**
 * 화면 스타일 (평평한 버튼, 둥근 입력칸, 색 알약 토글, 선 아이콘).
 * 외부 라이브러리 없이 직접 그린다.
 */
public class FlatUI
{
    static final Color BG          = Color.WHITE;
    static final Color BG_SOFT     = new Color(0xFAFAF8);
    static final Color LINE        = new Color(0xE4E3DE);
    static final Color LINE_STRONG = new Color(0xCFCEC8);
    static final Color TEXT        = new Color(0x1A1A19);
    static final Color TEXT_SUB    = new Color(0x8A8984);
    static final Color TEXT_OFF    = new Color(0xBCBBB5);
    static final Color PRIMARY     = new Color(0x141413);
    static final Color HOVER       = new Color(0xF3F2EF);
    static final Color PRESS       = new Color(0xE9E8E4);
    static final Color SELECT      = new Color(0xDCE9FB);
    static final int   ARC         = 14;

    // 레벨 알약 색 { 배경, 글자 }
    static final Color[] PILL_GRAY   = { new Color(0xECEBE7), new Color(0x3D3D3A) };
    static final Color[] PILL_BLUE   = { new Color(0xCFE3F8), new Color(0x0C447C) };
    static final Color[] PILL_GREEN  = { new Color(0xCDE9C4), new Color(0x1F5410) };
    static final Color[] PILL_AMBER  = { new Color(0xF7E0A8), new Color(0x6B4A05) };
    static final Color[] PILL_RED    = { new Color(0xF8CFCF), new Color(0x7A1F1F) };
    static final Color[] PILL_PURPLE = { new Color(0xE0DCFA), new Color(0x3C3489) };

    // 로그 글자색(LogFilterColor.ini)에서 알약 색 { 옅은 배경, 진한 글자 } 를 만든다. 기본색(검정)은 회색 알약.
    static Color[] pillFromLogColor(int nRgb)
    {
        nRgb &= 0xFFFFFF;
        if(nRgb == 0) return PILL_GRAY;
        int r = (nRgb >> 16) & 0xFF, g = (nRgb >> 8) & 0xFF, b = nRgb & 0xFF;
        Color bg = new Color(r + (255 - r) * 80 / 100, g + (255 - g) * 80 / 100, b + (255 - b) * 80 / 100);
        Color fg = new Color(r * 68 / 100, g * 68 / 100, b * 68 / 100);
        return new Color[] { bg, fg };
    }

    static final int ICON_NONE = -1;
    static final int ICON_PLAY = 0;
    static final int ICON_PAUSE = 1;
    static final int ICON_STOP = 2;
    static final int ICON_TRASH = 3;
    static final int ICON_FOLDER = 4;
    static final int ICON_DOTS = 5;
    static final int ICON_DOWN = 6;
    static final int ICON_UP = 7;
    static final int ICON_PHONE = 8;
    static final int ICON_SEARCH = 9;
    static final int ICON_REMOVE = 10;
    static final int ICON_MARKER = 11;
    static final int ICON_TAG = 12;
    static final int ICON_TAG_OFF = 13;
    static final int ICON_FUNNEL = 14;
    static final int ICON_CHECK = 15;
    static final int ICON_REFRESH = 16;
    static final int ICON_BOOKMARK = 17;
    static final int ICON_CLOSE = 18;
    static final int ICON_ARROW_DOWN = 19;
    static final int ICON_SIZE = 14;

    static final String KEY_ICON  = "flat.icon";
    static final String KEY_TRAIL = "flat.trail";

    private static String s_strUiFamily;
    private static String s_strMonoFamily;

    static String pickFamily(String[] arName)
    {
        for(int i = 0; i < arName.length; i++)
        {
            Font font = new Font(arName[i], Font.PLAIN, 12);
            // 없는 글꼴이면 Dialog 로 대체된다.
            if(!"Dialog".equalsIgnoreCase(font.getFamily()))
                return arName[i];
        }
        return "Dialog";
    }

    static Font uiFont(int nStyle, float fSize)
    {
        if(s_strUiFamily == null)
            s_strUiFamily = pickFamily(new String[] { ".AppleSystemUIFont", "Helvetica Neue", "Segoe UI" });
        return new Font(s_strUiFamily, nStyle, 12).deriveFont(fSize);
    }

    static String monoFamily()
    {
        if(s_strMonoFamily == null)
            s_strMonoFamily = pickFamily(new String[] { "Menlo", "Consolas", "DejaVu Sans Mono", "Monospaced" });
        return s_strMonoFamily;
    }

    static void quality(Graphics2D g)
    {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
    }

    static int prop(JComponent c, String strKey)
    {
        Object value = c.getClientProperty(strKey);
        return (value instanceof Integer) ? ((Integer)value).intValue() : ICON_NONE;
    }

    // 14 x 14 선 아이콘
    static void paintIcon(Graphics g0, int nIcon, int x, int y, Color color)
    {
        if(nIcon < 0) return;

        Graphics2D g = (Graphics2D)g0.create();
        quality(g);
        g.translate(x, y);
        g.setColor(color);
        g.setStroke(new BasicStroke(1.3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        Path2D.Float p = new Path2D.Float();
        switch(nIcon)
        {
            case ICON_PLAY:
                p.moveTo(4, 2.5f); p.lineTo(11, 7); p.lineTo(4, 11.5f); p.closePath();
                g.draw(p);
                break;
            case ICON_PAUSE:
                g.draw(new RoundRectangle2D.Float(3.5f, 2.5f, 2.4f, 9, 1.5f, 1.5f));
                g.draw(new RoundRectangle2D.Float(8.1f, 2.5f, 2.4f, 9, 1.5f, 1.5f));
                break;
            case ICON_STOP:
                g.draw(new RoundRectangle2D.Float(3, 3, 8, 8, 2.5f, 2.5f));
                break;
            case ICON_TRASH:
                g.draw(new Line2D.Float(2.5f, 4, 11.5f, 4));
                p.moveTo(3.6f, 4); p.lineTo(4.3f, 12); p.lineTo(9.7f, 12); p.lineTo(10.4f, 4);
                p.moveTo(5.4f, 4); p.lineTo(5.4f, 2.3f); p.lineTo(8.6f, 2.3f); p.lineTo(8.6f, 4);
                g.draw(p);
                break;
            case ICON_FOLDER:
                p.moveTo(2, 3.5f); p.lineTo(5.6f, 3.5f); p.lineTo(6.8f, 5); p.lineTo(12, 5); p.lineTo(12, 11.5f); p.lineTo(2, 11.5f); p.closePath();
                g.draw(p);
                break;
            case ICON_DOTS:
                g.fill(new Ellipse2D.Float(1.8f, 6, 2.2f, 2.2f));
                g.fill(new Ellipse2D.Float(5.9f, 6, 2.2f, 2.2f));
                g.fill(new Ellipse2D.Float(10, 6, 2.2f, 2.2f));
                break;
            case ICON_DOWN:
                p.moveTo(4, 5.5f); p.lineTo(7, 8.5f); p.lineTo(10, 5.5f);
                g.draw(p);
                break;
            case ICON_UP:
                p.moveTo(4, 8.5f); p.lineTo(7, 5.5f); p.lineTo(10, 8.5f);
                g.draw(p);
                break;
            case ICON_PHONE:
                g.draw(new RoundRectangle2D.Float(3.8f, 1.5f, 6.4f, 11, 2.5f, 2.5f));
                g.draw(new Line2D.Float(6.3f, 10.3f, 7.7f, 10.3f));
                break;
            case ICON_SEARCH:
                g.draw(new Ellipse2D.Float(2.3f, 2.3f, 6.6f, 6.6f));
                g.draw(new Line2D.Float(8.2f, 8.2f, 11.6f, 11.6f));
                break;
            case ICON_REMOVE:
                g.draw(new Ellipse2D.Float(2, 2, 10, 10));
                g.draw(new Line2D.Float(4.6f, 7, 9.4f, 7));
                break;
            case ICON_MARKER:
                p.moveTo(8.6f, 2.2f); p.lineTo(11.8f, 5.4f); p.lineTo(6.2f, 11); p.lineTo(3, 11); p.lineTo(3, 7.8f); p.closePath();
                g.draw(p);
                g.draw(new Line2D.Float(2.2f, 12.6f, 11.8f, 12.6f));
                break;
            case ICON_TAG:
            case ICON_TAG_OFF:
                p.moveTo(2.3f, 2.3f); p.lineTo(7, 2.3f); p.lineTo(11.8f, 7.1f); p.lineTo(7.1f, 11.8f); p.lineTo(2.3f, 7); p.closePath();
                g.draw(p);
                g.fill(new Ellipse2D.Float(4.3f, 4.3f, 1.6f, 1.6f));
                if(nIcon == ICON_TAG_OFF)
                    g.draw(new Line2D.Float(2, 12.4f, 12.4f, 2));
                break;
            case ICON_CHECK:
                p.moveTo(3, 7.4f); p.lineTo(5.9f, 10.3f); p.lineTo(11, 4.2f);
                g.draw(p);
                break;
            case ICON_REFRESH:
                g.draw(new java.awt.geom.Arc2D.Float(2.5f, 2.5f, 9, 9, 40, 280, java.awt.geom.Arc2D.OPEN));
                p.moveTo(8.6f, 2.2f); p.lineTo(10.9f, 3.9f); p.lineTo(8.9f, 5.9f);
                g.draw(p);
                break;
            case ICON_BOOKMARK:
                p.moveTo(4, 2.3f); p.lineTo(10, 2.3f); p.lineTo(10, 11.8f); p.lineTo(7, 9.3f); p.lineTo(4, 11.8f); p.closePath();
                g.draw(p);
                break;
            case ICON_CLOSE:
                g.draw(new Line2D.Float(4, 4, 10, 10));
                g.draw(new Line2D.Float(10, 4, 4, 10));
                break;
            case ICON_ARROW_DOWN:
                g.draw(new Line2D.Float(7, 2.5f, 7, 11));
                p.moveTo(3.4f, 7.6f); p.lineTo(7, 11.2f); p.lineTo(10.6f, 7.6f);
                g.draw(p);
                break;
            case ICON_FUNNEL:
                p.moveTo(2, 3); p.lineTo(12, 3); p.lineTo(8.3f, 7.4f); p.lineTo(8.3f, 11.6f); p.lineTo(5.7f, 10.4f); p.lineTo(5.7f, 7.4f); p.closePath();
                g.draw(p);
                break;
        }
        g.dispose();
    }

    // ---- 버튼 ----
    static class ButtonUI extends BasicButtonUI
    {
        final boolean m_bPrimary;

        ButtonUI(boolean bPrimary)
        {
            m_bPrimary = bPrimary;
        }

        public void installUI(JComponent c)
        {
            super.installUI(c);
            AbstractButton b = (AbstractButton)c;
            b.setOpaque(false);
            b.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
            b.setFocusPainted(false);
            b.setRolloverEnabled(true);
            b.setFont(uiFont(Font.PLAIN, 13f));
        }

        int contentWidth(AbstractButton b)
        {
            FontMetrics fm = b.getFontMetrics(b.getFont());
            String strText = b.getText() == null ? "" : b.getText();
            int nWidth = fm.stringWidth(strText);
            if(prop(b, KEY_ICON) >= 0) nWidth += ICON_SIZE + (strText.length() > 0 ? 6 : 0);
            if(prop(b, KEY_TRAIL) >= 0) nWidth += ICON_SIZE + 3;
            return nWidth;
        }

        public Dimension getPreferredSize(JComponent c)
        {
            return new Dimension(contentWidth((AbstractButton)c) + 22, 28);
        }

        public Dimension getMinimumSize(JComponent c)
        {
            return getPreferredSize(c);
        }

        public void paint(Graphics g0, JComponent c)
        {
            AbstractButton b = (AbstractButton)c;
            ButtonModel m = b.getModel();
            Graphics2D g = (Graphics2D)g0.create();
            quality(g);

            int w = c.getWidth(), h = c.getHeight();
            boolean bOn = m.isSelected();
            Color bg, fg, line;
            if(m_bPrimary)
            {
                bg = !m.isEnabled() ? new Color(0xCFCEC8) : (m.isPressed() ? new Color(0x45443F) : (m.isRollover() ? new Color(0x2E2E2B) : PRIMARY));
                fg = Color.WHITE;
                line = null;
            }
            else
            {
                bg = (m.isPressed() || bOn) ? PRESS : ((m.isRollover() && m.isEnabled()) ? HOVER : BG);
                fg = m.isEnabled() ? TEXT : TEXT_OFF;
                line = m.isEnabled() ? LINE_STRONG : LINE;
            }

            RoundRectangle2D.Float shape = new RoundRectangle2D.Float(0.5f, 0.5f, w - 1, h - 1, ARC, ARC);
            g.setColor(bg);
            g.fill(shape);
            if(line != null)
            {
                g.setColor(line);
                g.draw(shape);
            }

            String strText = b.getText() == null ? "" : b.getText();
            FontMetrics fm = g.getFontMetrics(b.getFont());
            int x = (w - contentWidth(b)) / 2;
            int nIconY = (h - ICON_SIZE) / 2;
            int nIcon = prop(b, KEY_ICON);
            if(nIcon >= 0)
            {
                FlatUI.paintIcon(g, nIcon, x, nIconY, fg);
                x += ICON_SIZE + (strText.length() > 0 ? 6 : 0);
            }
            g.setFont(b.getFont());
            g.setColor(fg);
            g.drawString(strText, x, (h - fm.getHeight()) / 2 + fm.getAscent());
            x += fm.stringWidth(strText);
            if(prop(b, KEY_TRAIL) >= 0)
                FlatUI.paintIcon(g, prop(b, KEY_TRAIL), x + 3, nIconY, m_bPrimary ? fg : (m.isEnabled() ? TEXT_SUB : TEXT_OFF));

            g.dispose();
        }
    }

    // ---- 알약 토글 (체크박스) ----
    static class PillUI extends BasicButtonUI
    {
        public void installUI(JComponent c)
        {
            super.installUI(c);
            AbstractButton b = (AbstractButton)c;
            b.setOpaque(false);
            b.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
            b.setFocusPainted(false);
            b.setRolloverEnabled(true);
            b.setFont(uiFont(Font.PLAIN, 12.5f));
        }

        public Dimension getPreferredSize(JComponent c)
        {
            AbstractButton b = (AbstractButton)c;
            FontMetrics fm = b.getFontMetrics(b.getFont().deriveFont(Font.BOLD));
            return new Dimension(fm.stringWidth(b.getText() == null ? "" : b.getText()) + 20, 26);
        }

        public Dimension getMinimumSize(JComponent c)
        {
            return getPreferredSize(c);
        }

        public void paint(Graphics g0, JComponent c)
        {
            AbstractButton b = (AbstractButton)c;
            ButtonModel m = b.getModel();
            Graphics2D g = (Graphics2D)g0.create();
            quality(g);

            int w = c.getWidth(), h = c.getHeight();
            Object value = b.getClientProperty("flat.pill");
            Color[] arColor = (value instanceof Color[]) ? (Color[])value : PILL_GRAY;

            RoundRectangle2D.Float shape = new RoundRectangle2D.Float(0.5f, 0.5f, w - 1, h - 1, ARC, ARC);
            Font font;
            if(m.isSelected())
            {
                g.setColor(arColor[0]);
                g.fill(shape);
                g.setColor(arColor[1]);
                font = b.getFont().deriveFont(Font.BOLD);
            }
            else
            {
                g.setColor(m.isRollover() ? HOVER : BG);
                g.fill(shape);
                g.setColor(LINE_STRONG);
                g.draw(shape);
                g.setColor(TEXT_OFF);
                font = b.getFont();
            }

            String strText = b.getText() == null ? "" : b.getText();
            g.setFont(font);
            FontMetrics fm = g.getFontMetrics();
            g.drawString(strText, (w - fm.stringWidth(strText)) / 2, (h - fm.getHeight()) / 2 + fm.getAscent());
            g.dispose();
        }
    }

    // ---- 작은 체크 (필터 사용 여부) ----
    static class CheckUI extends BasicButtonUI
    {
        public void installUI(JComponent c)
        {
            super.installUI(c);
            AbstractButton b = (AbstractButton)c;
            b.setOpaque(false);
            b.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
            b.setFocusPainted(false);
            b.setRolloverEnabled(true);
        }

        public Dimension getPreferredSize(JComponent c)
        {
            return new Dimension(20, 20);
        }

        public void paint(Graphics g0, JComponent c)
        {
            AbstractButton b = (AbstractButton)c;
            Graphics2D g = (Graphics2D)g0.create();
            quality(g);

            float x = (c.getWidth() - 14) / 2f, y = (c.getHeight() - 14) / 2f;
            RoundRectangle2D.Float box = new RoundRectangle2D.Float(x, y, 14, 14, 5, 5);
            if(b.getModel().isSelected())
            {
                g.setColor(new Color(0x55544F));
                g.fill(box);
                g.setColor(Color.WHITE);
                g.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                Path2D.Float p = new Path2D.Float();
                p.moveTo(x + 3.6f, y + 7.2f); p.lineTo(x + 6.1f, y + 9.7f); p.lineTo(x + 10.4f, y + 4.6f);
                g.draw(p);
            }
            else
            {
                g.setColor(BG);
                g.fill(box);
                g.setColor(LINE_STRONG);
                g.draw(box);
            }
            g.dispose();
        }
    }

    // ---- 둥근 테두리 패널 (입력칸 바탕) ----
    static class RoundPanel extends JPanel
    {
        private static final long serialVersionUID = 1L;

        RoundPanel()
        {
            super(new BorderLayout(6, 0));
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(0, 9, 0, 5));
        }

        public Dimension getPreferredSize()
        {
            Dimension d = super.getPreferredSize();
            d.height = 30;
            return d;
        }

        public Dimension getMinimumSize()
        {
            return new Dimension(60, 30);
        }

        protected void paintComponent(Graphics g0)
        {
            Graphics2D g = (Graphics2D)g0.create();
            quality(g);
            RoundRectangle2D.Float shape = new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1, getHeight() - 1, ARC, ARC);
            g.setColor(BG_SOFT);
            g.fill(shape);
            g.setColor(LINE);
            g.draw(shape);
            g.dispose();
        }
    }

    // 아이콘 + 회색 글자
    static class IconLabel extends JComponent
    {
        private static final long serialVersionUID = 1L;
        final int    m_nIcon;
        final String m_strText;

        IconLabel(int nIcon, String strText)
        {
            m_nIcon = nIcon;
            m_strText = strText;
            setFont(uiFont(Font.PLAIN, 13f));
        }

        public Dimension getPreferredSize()
        {
            FontMetrics fm = getFontMetrics(getFont());
            return new Dimension((m_nIcon >= 0 ? ICON_SIZE + 6 : 0) + fm.stringWidth(m_strText), 20);
        }

        protected void paintComponent(Graphics g0)
        {
            Graphics2D g = (Graphics2D)g0.create();
            quality(g);
            int x = 0;
            if(m_nIcon >= 0)
            {
                paintIcon(g, m_nIcon, 0, (getHeight() - ICON_SIZE) / 2, TEXT_SUB);
                x = ICON_SIZE + 6;
            }
            g.setFont(getFont());
            g.setColor(TEXT_SUB);
            FontMetrics fm = g.getFontMetrics();
            g.drawString(m_strText, x, (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
            g.dispose();
        }
    }

    // ---- 기기 아이콘 (22 x 16). AvdBar 와 같은 규칙 ----
    //   종류 : 폰(iphone.gen3) / 태블릿(ipad.landscape) / 워치(applewatch) / TV(tv) / 차량(car)
    //   무선 : 폰 양옆에 전파 (iphone.gen3.radiowaves.left.and.right)
    //   이름을 알 수 없는 에뮬레이터 : 점선 네모 안의 물음표 (questionmark.square.dashed)
    //   색   : 연결됨 초록, 그 외(offline, unauthorized 등) 주황
    static final int   GLYPH_WIRELESS = 100;
    static final int   GLYPH_WIDTH    = 22;
    static final int   GLYPH_HEIGHT   = 16;
    static final Color DEVICE_GREEN   = new Color(0x34C759);
    static final Color DEVICE_ORANGE  = new Color(0xFF9500);

    static void paintDeviceGlyph(Graphics g0, int nGlyph, int x, int y, Color color)
    {
        Graphics2D g = (Graphics2D)g0.create();
        quality(g);
        g.translate(x, y);
        g.setColor(color);
        g.setStroke(new BasicStroke(1.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        Path2D.Float p = new Path2D.Float();

        switch(nGlyph)
        {
            case DeviceInfo.KIND_TABLET:
                // 가로로 놓인 태블릿 + 카메라 점
                g.draw(new RoundRectangle2D.Float(2.2f, 2.3f, 17.6f, 11.4f, 3.2f, 3.2f));
                g.fill(new Ellipse2D.Float(4.2f, 7.3f, 1.4f, 1.4f));
                break;
            case DeviceInfo.KIND_WATCH:
                // 본체 + 위아래 줄 + 용두
                g.draw(new RoundRectangle2D.Float(7, 3.8f, 8, 8.4f, 3, 3));
                p.moveTo(8.6f, 3.8f); p.lineTo(9.2f, 0.9f); p.lineTo(12.8f, 0.9f); p.lineTo(13.4f, 3.8f);
                p.moveTo(8.6f, 12.2f); p.lineTo(9.2f, 15.1f); p.lineTo(12.8f, 15.1f); p.lineTo(13.4f, 12.2f);
                g.draw(p);
                g.draw(new Line2D.Float(16.4f, 6.6f, 16.4f, 8.4f));
                break;
            case DeviceInfo.KIND_TV:
                g.draw(new RoundRectangle2D.Float(2.6f, 1.5f, 16.8f, 10.4f, 2.6f, 2.6f));
                g.draw(new Line2D.Float(7.2f, 14.4f, 14.8f, 14.4f));
                break;
            case DeviceInfo.KIND_CAR:
                // 지붕 + 차체 + 전조등 + 바퀴
                p.moveTo(5.6f, 7); p.lineTo(7.2f, 3.2f); p.lineTo(14.8f, 3.2f); p.lineTo(16.4f, 7);
                g.draw(p);
                g.draw(new RoundRectangle2D.Float(3.4f, 7, 15.2f, 5.2f, 2.6f, 2.6f));
                g.fill(new Ellipse2D.Float(5.6f, 8.9f, 1.5f, 1.5f));
                g.fill(new Ellipse2D.Float(14.9f, 8.9f, 1.5f, 1.5f));
                g.draw(new Line2D.Float(5.6f, 12.4f, 5.6f, 14));
                g.draw(new Line2D.Float(16.4f, 12.4f, 16.4f, 14));
                break;
            case DeviceInfo.KIND_UNKNOWN:
                g.setStroke(new BasicStroke(1.3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 10, new float[] { 2.2f, 2.4f }, 0));
                g.draw(new RoundRectangle2D.Float(4.2f, 1.2f, 13.6f, 13.6f, 3.4f, 3.4f));
                g.setFont(uiFont(Font.BOLD, 10.5f));
                FontMetrics fm = g.getFontMetrics();
                g.drawString("?", 11 - fm.stringWidth("?") / 2f, 8 + (fm.getAscent() - fm.getDescent()) / 2f);
                break;
            default:
                // 폰 본체 + 위쪽 스피커 홈
                g.draw(new RoundRectangle2D.Float(7.3f, 0.8f, 7.4f, 14.4f, 3.2f, 3.2f));
                g.draw(new Line2D.Float(10.1f, 3, 11.9f, 3));
                if(nGlyph == GLYPH_WIRELESS)
                {
                    // 양옆 전파 (안쪽, 바깥쪽)
                    g.draw(new java.awt.geom.Arc2D.Float(11 - 6.6f, 8 - 6.6f, 13.2f, 13.2f, 150, 60, java.awt.geom.Arc2D.OPEN));
                    g.draw(new java.awt.geom.Arc2D.Float(11 - 6.6f, 8 - 6.6f, 13.2f, 13.2f, -30, 60, java.awt.geom.Arc2D.OPEN));
                    g.draw(new java.awt.geom.Arc2D.Float(11 - 9.8f, 8 - 9.8f, 19.6f, 19.6f, 152, 56, java.awt.geom.Arc2D.OPEN));
                    g.draw(new java.awt.geom.Arc2D.Float(11 - 9.8f, 8 - 9.8f, 19.6f, 19.6f, -28, 56, java.awt.geom.Arc2D.OPEN));
                }
                break;
        }
        g.dispose();
    }

    // 줄 번호 앞의 표시 점 (color 가 null 이면 자리만 차지)
    static class DotIcon implements javax.swing.Icon
    {
        final Color m_color;

        DotIcon(Color color)
        {
            m_color = color;
        }

        public int getIconWidth()  { return 8; }
        public int getIconHeight() { return 8; }

        public void paintIcon(Component c, Graphics g0, int x, int y)
        {
            if(m_color == null) return;
            Graphics2D g = (Graphics2D)g0.create();
            quality(g);
            g.setColor(m_color);
            g.fill(new Ellipse2D.Float(x + 0.5f, y + 0.5f, 7, 7));
            g.dispose();
        }
    }

    // 북마크(더블클릭으로 표시한 줄) 색 : 줄 번호 앞의 점, 왼쪽 위치 막대, 북마크 목록이 모두 같은 파란색을 쓴다.
    static final Color BOOKMARK_BLUE = new Color(0x2F7BF5);
    static final javax.swing.Icon DOT_MARK  = new DotIcon(BOOKMARK_BLUE);
    static final javax.swing.Icon DOT_BLANK = new DotIcon(null);

    // ---- 두 칸 전환 버튼 (Android / iOS) ----
    static class SegmentUI extends BasicButtonUI
    {
        public void installUI(JComponent c)
        {
            super.installUI(c);
            AbstractButton b = (AbstractButton)c;
            b.setOpaque(false);
            b.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
            b.setFocusPainted(false);
            b.setFont(uiFont(Font.PLAIN, 12.5f));
        }

        public Dimension getPreferredSize(JComponent c)
        {
            return new Dimension(80, 26);
        }

        public void paint(Graphics g0, JComponent c)
        {
            AbstractButton b = (AbstractButton)c;
            Graphics2D g = (Graphics2D)g0.create();
            quality(g);
            int w = c.getWidth(), h = c.getHeight();
            boolean bOn = b.getModel().isSelected();
            if(bOn)
            {
                RoundRectangle2D.Float shape = new RoundRectangle2D.Float(0.5f, 0.5f, w - 1, h - 1, 10, 10);
                g.setColor(BG);
                g.fill(shape);
                g.setColor(LINE_STRONG);
                g.draw(shape);
            }
            g.setFont(bOn ? b.getFont().deriveFont(Font.BOLD) : b.getFont());
            g.setColor(bOn ? TEXT : TEXT_SUB);
            FontMetrics fm = g.getFontMetrics();
            g.drawString(b.getText(), (w - fm.stringWidth(b.getText())) / 2, (h - fm.getHeight()) / 2 + fm.getAscent());
            g.dispose();
        }
    }

    // 전환 버튼의 회색 바탕
    static class SegmentPanel extends JPanel
    {
        private static final long serialVersionUID = 1L;

        SegmentPanel()
        {
            super(new java.awt.GridLayout(1, 0, 2, 0));
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(3, 3, 3, 3));
        }

        protected void paintComponent(Graphics g0)
        {
            Graphics2D g = (Graphics2D)g0.create();
            quality(g);
            g.setColor(new Color(0xEFEEEA));
            g.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 14, 14));
            g.dispose();
        }
    }

    // 기기 목록 한 줄 : [폰 아이콘] 기기 ID / 연결 방식   [체크]
    static class DeviceRenderer extends JComponent implements javax.swing.ListCellRenderer
    {
        private static final long serialVersionUID = 1L;
        String  m_strMain = "";
        String  m_strSub = "";
        String  m_strName = "";
        int     m_nGlyph = DeviceInfo.KIND_PHONE;
        Color   m_glyphColor = DEVICE_GREEN;
        boolean m_bSelected;
        java.util.Map<String, String> m_hmName;   // 기기 ID -> 기기 이름
        java.util.Map<String, DeviceInfo> m_hmInfo;   // 기기 ID -> 종류, API 레벨

        public Component getListCellRendererComponent(javax.swing.JList list, Object value, int index, boolean isSelected, boolean cellHasFocus)
        {
            String strText = String.valueOf(value).trim();
            int nParen = strText.lastIndexOf(" (");
            if(nParen > 0 && strText.endsWith(")"))
            {
                m_strMain = strText.substring(0, nParen).trim();
                m_strSub = strText.substring(nParen + 2, strText.length() - 1);
            }
            else
            {
                m_strMain = strText;
                m_strSub = "";
            }
            m_bSelected = isSelected;

            // 연결 방식에 따라 아이콘을 다르게 한다. (USB / Wi-Fi / 에뮬레이터)
            //   iOS     : "UDID (USB)", "UDID (Network)"
            //   Android : "emulator-5554", "192.168.0.10:5555" 또는 "adb-xxxx._adb-tls-connect._tcp" (무선), 그 외는 USB
            String strType;
            if(m_strSub.equalsIgnoreCase("Network"))
                strType = "Wi-Fi";
            else if(m_strSub.equalsIgnoreCase("USB"))
                strType = "USB";
            else if(m_strMain.startsWith("emulator-"))
                strType = "Emulator";
            else if(m_strMain.indexOf(':') > 0 || m_strMain.contains("._adb"))
                strType = "Wi-Fi";
            else
                strType = "USB";
            // 아이콘 : 이름 모르는 에뮬레이터는 물음표, 무선은 전파 달린 폰, 그 외는 기기 종류대로
            DeviceInfo info = (m_hmInfo == null) ? null : m_hmInfo.get(m_strMain.indexOf(' ') > 0 ? m_strMain.substring(0, m_strMain.indexOf(' ')) : m_strMain);
            int nKind = (info == null) ? DeviceInfo.KIND_PHONE : info.m_nKind;
            if(nKind == DeviceInfo.KIND_UNKNOWN) m_nGlyph = nKind;
            else if(strType.equals("Wi-Fi")) m_nGlyph = GLYPH_WIRELESS;
            else m_nGlyph = nKind;
            String strState = m_strMain.indexOf(' ') > 0 ? m_strMain.substring(m_strMain.indexOf(' ')).trim() : "";   // offline, unauthorized 등
            if(m_strMain.indexOf(' ') > 0) m_strMain = m_strMain.substring(0, m_strMain.indexOf(' '));
            m_strSub = strType + (strState.length() > 0 ? " \u00B7 " + strState : "");
            if(info != null && info.m_strApi != null)
                m_strSub += " \u00B7 API " + info.m_strApi;
            boolean bReady = (strState.length() == 0 || strState.equals("device"));
            m_glyphColor = (bReady && nKind != DeviceInfo.KIND_UNKNOWN) ? DEVICE_GREEN : DEVICE_ORANGE;

            // 기기 이름을 알고 있으면 이름을 크게, ID 는 아래 작은 글씨로 보여준다.
            String strKey = m_strMain.indexOf(' ') > 0 ? m_strMain.substring(0, m_strMain.indexOf(' ')) : m_strMain;
            String strName = (m_hmName == null) ? null : m_hmName.get(strKey);
            m_strName = (strName == null) ? "" : strName;
            if(m_strName.length() > 0)
                m_strSub = m_strMain + (m_strSub.length() > 0 ? " \u00B7 " + m_strSub : "");
            return this;
        }

        protected void paintComponent(Graphics g0)
        {
            Graphics2D g = (Graphics2D)g0.create();
            quality(g);
            int w = getWidth(), h = getHeight();
            Color fg = m_bSelected ? new Color(0x0C447C) : TEXT;
            if(m_strName.length() > 0)
            {
                if(m_bSelected)
                {
                    g.setColor(SELECT);
                    g.fill(new RoundRectangle2D.Float(0, 1, w, h - 2, 12, 12));
                }
                paintDeviceGlyph(g, m_nGlyph, 6, (h - GLYPH_HEIGHT) / 2, m_glyphColor);
                g.setFont(uiFont(Font.PLAIN, 13f));
                g.setColor(fg);
                g.drawString(m_strName, 36, 18);
                g.setFont(new Font(monoFamily(), Font.PLAIN, 10));
                g.setColor(m_bSelected ? fg : TEXT_SUB);
                g.drawString(m_strSub, 36, 33);
                if(m_bSelected)
                    paintIcon(g, ICON_CHECK, w - 24, (h - ICON_SIZE) / 2, fg);
                g.dispose();
                return;
            }
            if(m_bSelected)
            {
                g.setColor(SELECT);
                g.fill(new RoundRectangle2D.Float(0, 1, w, h - 2, 12, 12));
            }
            paintDeviceGlyph(g, m_nGlyph, 6, (h - GLYPH_HEIGHT) / 2, m_glyphColor);

            g.setFont(new Font(monoFamily(), Font.PLAIN, 11));
            FontMetrics fm = g.getFontMetrics();
            String strMain = m_strMain;
            int nMax = w - 36 - 26;
            while(strMain.length() > 4 && fm.stringWidth(strMain) > nMax)
                strMain = strMain.substring(0, strMain.length() - 2) + "\u2026";
            g.setColor(fg);
            if(m_strSub.length() > 0)
            {
                g.drawString(strMain, 36, 17);
                g.setFont(uiFont(Font.PLAIN, 11f));
                g.setColor(m_bSelected ? fg : TEXT_SUB);
                g.drawString(m_strSub, 36, 32);
            }
            else
                g.drawString(strMain, 36, (h - fm.getHeight()) / 2 + fm.getAscent());

            if(m_bSelected)
                paintIcon(g, ICON_CHECK, w - 24, (h - ICON_SIZE) / 2, fg);
            g.dispose();
        }
    }

    // ---- 조립용 함수 ----
    static void button(AbstractButton b, boolean bPrimary, int nIcon, int nTrail)
    {
        b.putClientProperty(KEY_ICON, Integer.valueOf(nIcon));
        b.putClientProperty(KEY_TRAIL, Integer.valueOf(nTrail));
        b.setUI(new ButtonUI(bPrimary));
    }

    static void pill(JCheckBox check, Color[] arColor)
    {
        check.putClientProperty("flat.pill", arColor);
        if(!(check.getUI() instanceof PillUI))
            check.setUI(new PillUI());
        check.repaint();
    }

    static void plainTextField(final JTextField textField)
    {
        textField.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
        textField.setOpaque(false);
        textField.setFont(uiFont(Font.PLAIN, 13f));
        textField.setForeground(TEXT);
        textField.setCaretColor(TEXT);
    }

    // [아이콘 Label | 입력칸 | 체크]
    static JPanel field(int nIcon, String strLabel, final JTextField textField, final JCheckBox check, String strToolTip)
    {
        RoundPanel panel = new RoundPanel();
        IconLabel label = new IconLabel(nIcon, strLabel);
        plainTextField(textField);
        textField.setColumns(3);   // 입력된 글자 길이와 무관하게 칸 너비가 비율대로 나뉘도록 한다.
        if(strToolTip != null)
        {
            label.setToolTipText(strToolTip);
            textField.setToolTipText(strToolTip);
        }
        panel.add(label, BorderLayout.WEST);
        panel.add(textField, BorderLayout.CENTER);
        if(check != null)
        {
            check.setUI(new CheckUI());
            check.setToolTipText("Enable / disable");
            check.addItemListener(new ItemListener()
            {
                public void itemStateChanged(ItemEvent e)
                {
                    textField.setForeground(check.isSelected() ? TEXT : TEXT_OFF);
                }
            });
            textField.setForeground(check.isSelected() ? TEXT : TEXT_OFF);
            panel.add(check, BorderLayout.EAST);
        }
        return panel;
    }

    static JLabel subLabel(String strText)
    {
        JLabel label = new JLabel(strText);
        label.setFont(uiFont(Font.PLAIN, 12.5f));
        label.setForeground(TEXT_SUB);
        return label;
    }

    // 표 머리글 : 흰 바탕, 회색 글자, 아래 가는 선
    static class HeaderRenderer extends DefaultTableCellRenderer
    {
        private static final long serialVersionUID = 1L;

        public Component getTableCellRendererComponent(javax.swing.JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column)
        {
            JLabel label = (JLabel)super.getTableCellRendererComponent(table, value, false, false, row, column);
            label.setHorizontalAlignment(SwingConstants.LEFT);
            label.setFont(uiFont(Font.PLAIN, 12f));
            label.setForeground(TEXT_SUB);
            label.setBackground(BG);
            label.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, LINE),
                    BorderFactory.createEmptyBorder(5, 7, 5, 4)));
            return label;
        }
    }
}
