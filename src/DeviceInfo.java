import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.util.HashMap;

/**
 * 기기 종류(폰 / 태블릿 / 워치 / TV / 차량) 판별.
 * 에뮬레이터는 AVD 설정 파일(~/.android/avd)을 읽어 판별한다. (AvdBar 와 같은 규칙)
 */
public class DeviceInfo
{
    static final int KIND_PHONE   = 0;
    static final int KIND_TABLET  = 1;
    static final int KIND_WATCH   = 2;
    static final int KIND_TV      = 3;
    static final int KIND_CAR     = 4;
    static final int KIND_UNKNOWN = 5;   // 실행 중이지만 AVD 이름을 알 수 없는 에뮬레이터

    int    m_nKind = KIND_PHONE;
    String m_strApi;                     // 에뮬레이터의 API 레벨 (예: "36")

    static String avdHome()
    {
        String strEnv = System.getenv("ANDROID_AVD_HOME");
        if(strEnv != null && strEnv.length() > 0) return strEnv;
        return System.getProperty("user.home", "") + "/.android/avd";
    }

    static HashMap<String, String> readIni(String strPath)
    {
        HashMap<String, String> map = new HashMap<String, String>();
        BufferedReader reader = null;
        try
        {
            reader = new BufferedReader(new InputStreamReader(new FileInputStream(strPath), "UTF-8"));
            String strLine;
            while((strLine = reader.readLine()) != null)
            {
                int nEq = strLine.indexOf('=');
                if(nEq <= 0) continue;
                map.put(strLine.substring(0, nEq).trim(), strLine.substring(nEq + 1).trim());
            }
        }
        catch(Exception e)
        {
            // 파일이 없으면 빈 설정으로 본다.
        }
        finally
        {
            try { if(reader != null) reader.close(); } catch(Exception e) {}
        }
        return map;
    }

    /** AVD 이름으로 종류와 API 레벨을 읽는다. */
    static DeviceInfo loadAvd(String strName)
    {
        DeviceInfo info = new DeviceInfo();
        String strHome = avdHome();
        HashMap<String, String> top = readIni(strHome + "/" + strName + ".ini");
        String strDir = top.get("path");
        if(strDir == null || !new File(strDir).exists())
            strDir = strHome + "/" + strName + ".avd";
        HashMap<String, String> cfg = readIni(strDir + "/config.ini");

        String strApi = top.get("target");
        if(strApi != null) strApi = strApi.replace("android-", "");
        String strSysDir = cfg.get("image.sysdir.1");
        if(strApi == null && strSysDir != null)
        {
            String[] arPart = strSysDir.split("/");
            for(int i = 0; i < arPart.length; i++)
                if(arPart[i].startsWith("android-")) { strApi = arPart[i].substring(8); break; }
        }
        if(strApi != null && strApi.endsWith(".0")) strApi = strApi.substring(0, strApi.length() - 2);
        info.m_strApi = strApi;

        String strTags = join(cfg.get("tag.id"), cfg.get("tag.ids"), strSysDir);
        String strDevice = cfg.get("hw.device.name") == null ? "" : cfg.get("hw.device.name");
        if(strTags.contains("wear") || strDevice.startsWith("wear")) info.m_nKind = KIND_WATCH;
        else if(strTags.contains("tv") || strDevice.startsWith("tv_")) info.m_nKind = KIND_TV;
        else if(strTags.contains("automotive") || strDevice.startsWith("automotive")) info.m_nKind = KIND_CAR;
        else if(isTablet(strDevice, cfg)) info.m_nKind = KIND_TABLET;
        else info.m_nKind = KIND_PHONE;
        return info;
    }

    static String join(String a, String b, String c)
    {
        StringBuilder sb = new StringBuilder();
        String[] ar = { a, b, c };
        for(int i = 0; i < ar.length; i++)
            if(ar[i] != null) sb.append(sb.length() > 0 ? "," : "").append(ar[i]);
        return sb.toString();
    }

    static boolean isTablet(String strDevice, HashMap<String, String> cfg)
    {
        String strLower = strDevice.toLowerCase();
        String[] arWord = { "tablet", "pixel_c", "nexus 7", "nexus 9", "nexus 10", "desktop" };
        for(int i = 0; i < arWord.length; i++)
            if(strLower.contains(arWord[i])) return true;
        try
        {
            double w = Double.parseDouble(cfg.get("hw.lcd.width"));
            double h = Double.parseDouble(cfg.get("hw.lcd.height"));
            double d = Double.parseDouble(cfg.get("hw.lcd.density"));
            if(d <= 0) return false;
            return Math.min(w, h) / d * 160 >= 600;   // 짧은 변이 600dp 이상이면 태블릿
        }
        catch(Exception e)
        {
            return false;
        }
    }

    /** 실제 Android 기기 : ro.build.characteristics 값(예: "phone", "tablet", "nosdcard,watch")으로 판별 */
    static int kindFromCharacteristics(String strValue)
    {
        if(strValue == null) return KIND_PHONE;
        String strLower = strValue.toLowerCase();
        if(strLower.contains("watch")) return KIND_WATCH;
        if(strLower.contains("tv")) return KIND_TV;
        if(strLower.contains("automotive")) return KIND_CAR;
        if(strLower.contains("tablet")) return KIND_TABLET;
        return KIND_PHONE;
    }

    /** iOS 기기 : DeviceClass 값(iPhone, iPad, Watch, AppleTV)으로 판별 */
    static int kindFromIosClass(String strValue)
    {
        if(strValue == null) return KIND_PHONE;
        String strLower = strValue.toLowerCase();
        if(strLower.contains("ipad")) return KIND_TABLET;
        if(strLower.contains("watch")) return KIND_WATCH;
        if(strLower.contains("tv")) return KIND_TV;
        return KIND_PHONE;
    }
}
