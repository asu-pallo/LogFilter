import java.awt.Color;
import java.text.SimpleDateFormat;
import java.util.StringTokenizer;

/**
 * 
 */

/**
 * 
 */
public class LogCatParser implements ILogParser
{
    final String TOKEN_KERNEL= "<>[]";
    final String TOKEN_SPACE = " ";
    final String TOKEN_TAB = "\t";
    final String TOKEN_LINEFEED = "\n";
    final String TOKEN_SLASH = "/";
    final String TOKEN       = "/()";
    final String TOKEN_PID   = "/() ";
    final String TOKEN_LOG   = "/<> ";
    final String TOKEN_MESSAGE = "'";
    
    private LogInfo mPrevLogInfo = null;
    
    public Color getColor(LogInfo logInfo)
    {
        if(logInfo.m_strLogLV == null) return Color.BLACK;
        
        if(logInfo.m_strLogLV.equals("FATAL") || logInfo.m_strLogLV.equals("F"))
            return new Color(LogColor.COLOR_FATAL);
        if(logInfo.m_strLogLV.equalsIgnoreCase("ERROR") || logInfo.m_strLogLV.equals("E") || logInfo.m_strLogLV.equals("3") || logInfo.m_strLogLV.equals("오류"))
            return new Color(LogColor.COLOR_ERROR);
        else if(logInfo.m_strLogLV.equals("WARN") || logInfo.m_strLogLV.equals("W") || logInfo.m_strLogLV.equals("4") || logInfo.m_strLogLV.equals("결함") || logInfo.m_strLogLV.equalsIgnoreCase("Fault"))
            return new Color(LogColor.COLOR_WARN);
        else if(logInfo.m_strLogLV.equals("INFO") || logInfo.m_strLogLV.equals("I") || logInfo.m_strLogLV.equals("6"))
            return new Color(LogColor.COLOR_INFO);
        else if(logInfo.m_strLogLV.equals("DEBUG") || logInfo.m_strLogLV.equals("D") || logInfo.m_strLogLV.equals("7"))
            return new Color(LogColor.COLOR_DEBUG);
        else if(logInfo.m_strLogLV.equals("0"))
            return new Color(LogColor.COLOR_0);
        else if(logInfo.m_strLogLV.equals("1"))
            return new Color(LogColor.COLOR_1);
        else if(logInfo.m_strLogLV.equals("2"))
            return new Color(LogColor.COLOR_2);
        else if(logInfo.m_strLogLV.equals("5"))
            return new Color(LogColor.COLOR_5);
        else
            return Color.BLACK;
    }

    public int getLogLV(LogInfo logInfo)
    {
        if(logInfo.m_strLogLV == null) return LogInfo.LOG_LV_VERBOSE;
        
        if(logInfo.m_strLogLV.equals("FATAL") || logInfo.m_strLogLV.equals("F"))
            return LogInfo.LOG_LV_FATAL;
        if(logInfo.m_strLogLV.equals("ERROR") || logInfo.m_strLogLV.equals("E"))
            return LogInfo.LOG_LV_ERROR;
        else if(logInfo.m_strLogLV.equals("WARN") || logInfo.m_strLogLV.equals("W"))
            return LogInfo.LOG_LV_WARN;
        else if(logInfo.m_strLogLV.equals("INFO") || logInfo.m_strLogLV.equals("I"))
            return LogInfo.LOG_LV_INFO;
        else if(logInfo.m_strLogLV.equals("DEBUG") || logInfo.m_strLogLV.equals("D"))
            return LogInfo.LOG_LV_DEBUG;
        else
            return LogInfo.LOG_LV_VERBOSE;
    }
    
//04-17 09:01:18.910 D/LightsService(  139): BKL : 106
    public boolean isNormal(String strText)
    {
        if(strText.length() < 22) return false;

        String strLevel = (String)strText.substring(19, 21);
        if(strLevel.equals("D/")
                || strLevel.equals("V/")
                || strLevel.equals("I/")
                || strLevel.equals("W/")
                || strLevel.equals("E/")
                || strLevel.equals("F/")
                )
            return true;
        return false;
    }

//04-20 12:06:02.125   146   179 D BatteryService: update start    
    public boolean isThreadTime(String strText)
    {
        if(strText.length() < 34) return false;

        String strLevel = (String)strText.substring(31, 33);
        if(strLevel.equals("D ")
                || strLevel.equals("V ")
                || strLevel.equals("I ")
                || strLevel.equals("W ")
                || strLevel.equals("E ")
                || strLevel.equals("F ")
                )
            return true;
        return false;
    }
    
//    <4>[19553.494855] [DEBUG] USB_SEL(1) HIGH set USB mode 
    public boolean isKernel(String strText)
    {
        if(strText.length() < 18) return false;

        String strLevel = (String)strText.substring(1, 2);
        if(strLevel.equals("0")
                || strLevel.equals("1")
                || strLevel.equals("2")
                || strLevel.equals("3")
                || strLevel.equals("4")
                || strLevel.equals("5")
                || strLevel.equals("6")
                || strLevel.equals("7")
                )
            return true;
        return false;
    }
    
    public LogInfo getNormal(String strText)
    {
        LogInfo logInfo = new LogInfo();
        
        StringTokenizer stk = new StringTokenizer(strText, TOKEN_PID, false);
        if(stk.hasMoreElements())
            logInfo.m_strDate = stk.nextToken();
        if(stk.hasMoreElements())
            logInfo.m_strTime = stk.nextToken();
        if(stk.hasMoreElements())
            logInfo.m_strLogLV = stk.nextToken().trim();
        if(stk.hasMoreElements())
            logInfo.m_strTag = stk.nextToken();
        if(stk.hasMoreElements())
            logInfo.m_strPid = stk.nextToken().trim();
        if(stk.hasMoreElements())
        {
            logInfo.m_strMessage = stk.nextToken(TOKEN_MESSAGE);
            while(stk.hasMoreElements())
            {
                logInfo.m_strMessage += stk.nextToken(TOKEN_MESSAGE);
            }
            logInfo.m_strMessage = logInfo.m_strMessage.replaceFirst("\\): ", "");
        }
        logInfo.m_TextColor = getColor(logInfo);
        return logInfo;
    }

    public LogInfo getThreadTime(String strText)
    {
        LogInfo logInfo = new LogInfo();
        
        StringTokenizer stk = new StringTokenizer(strText, TOKEN_SPACE, false);
        if(stk.hasMoreElements())
            logInfo.m_strDate = stk.nextToken();
        if(stk.hasMoreElements())
            logInfo.m_strTime = stk.nextToken();
        if(stk.hasMoreElements())
            logInfo.m_strPid = stk.nextToken().trim();
        if(stk.hasMoreElements())
            logInfo.m_strThread = stk.nextToken().trim();
        if(stk.hasMoreElements())
            logInfo.m_strLogLV = stk.nextToken().trim();
        if(stk.hasMoreElements())
            logInfo.m_strTag = stk.nextToken();
        if(stk.hasMoreElements())
        {
            logInfo.m_strMessage = stk.nextToken(TOKEN_MESSAGE);
            while(stk.hasMoreElements())
            {
                logInfo.m_strMessage += stk.nextToken(TOKEN_MESSAGE);
            }
            logInfo.m_strMessage = logInfo.m_strMessage.replaceFirst("\\): ", "");
        }
        logInfo.m_TextColor = getColor(logInfo);
        return logInfo;
    }

    public LogInfo getKernel(String strText)
    {
        LogInfo logInfo = new LogInfo();
        
        StringTokenizer stk = new StringTokenizer(strText, TOKEN_KERNEL, false);
        if(stk.hasMoreElements())
            logInfo.m_strLogLV = stk.nextToken();
        if(stk.hasMoreElements())
            logInfo.m_strTime = stk.nextToken();
        if(stk.hasMoreElements())
        {
            logInfo.m_strMessage = stk.nextToken(TOKEN_KERNEL);
            while(stk.hasMoreElements())
            {
                logInfo.m_strMessage += " " + stk.nextToken(TOKEN_SPACE);
            }
            logInfo.m_strMessage = logInfo.m_strMessage.replaceFirst("  ", "");
        }
        logInfo.m_TextColor = getColor(logInfo);
        return logInfo;
    }

	/**
	 * idevicesyslog 는 ASCII 가 아닌 문자(한글, 이모지 등)를 vis 형식으로 출력한다.
	 *   예) \M-p\M^_\M^N\M-% = F0 9F 8E A5 (UTF-8) = 이모지
	 * 이를 원래의 UTF-8 문자열로 복원한다.
	 *   \M-c : 0x80 | c
	 *   \M^c : 0x80 | (c ^ 0x40), \M^? 는 0xFF
	 *   \ooo : 8진수 (0x80 이상, 그리고 \134 = '\')
	 */
	static String decodeVis(String strText) {
		if (strText == null || strText.indexOf('\\') < 0)
			return strText;

		int length = strText.length();
		StringBuilder sb = new StringBuilder(length);
		java.io.ByteArrayOutputStream bytes = new java.io.ByteArrayOutputStream();

		for (int i = 0; i < length; i++) {
			char c = strText.charAt(i);
			int value = -1;

			if (c == '\\' && i + 3 < length) {
				char c1 = strText.charAt(i + 1);
				char c2 = strText.charAt(i + 2);
				char c3 = strText.charAt(i + 3);

				if (c1 == 'M' && c2 == '-' && c3 > 0x20 && c3 < 0x7F) {
					value = 0x80 | c3;
				} else if (c1 == 'M' && c2 == '^' && c3 == '?') {
					value = 0xFF;
				} else if (c1 == 'M' && c2 == '^' && c3 >= '@' && c3 <= '_') {
					value = 0x80 | (c3 ^ 0x40);
				} else if (c1 >= '0' && c1 <= '3' && c2 >= '0' && c2 <= '7' && c3 >= '0' && c3 <= '7') {
					int octal = ((c1 - '0') << 6) | ((c2 - '0') << 3) | (c3 - '0');
					if (octal >= 0x80 || octal == '\\')
						value = octal;
				}
			}

			if (value >= 0x80) {
				bytes.write(value);
				i += 3;
				continue;
			}

			if (bytes.size() > 0) {
				sb.append(new String(bytes.toByteArray(), java.nio.charset.StandardCharsets.UTF_8));
				bytes.reset();
			}

			if (value >= 0) {
				sb.append((char) value);
				i += 3;
			} else {
				sb.append(c);
			}
		}

		if (bytes.size() > 0)
			sb.append(new String(bytes.toByteArray(), java.nio.charset.StandardCharsets.UTF_8));

		return sb.toString();
	}

	public LogInfo getIOS(String strText) {
		return getIOS(strText, true);
	}
	
	public LogInfo getIOS(String strText, boolean isRealTime) {
		strText = decodeVis(strText);
		LogInfo logInfo = new LogInfo();
		boolean existPid = false;
		StringTokenizer stk = null;
		String value = null;
		int splitCount = strText.split("\t").length;
		boolean isXcodeLog = strText.contains("+0900\t") && splitCount >= 3;

		logInfo.initValue();
		
		if (strText.equals("[connected]")) {
			logInfo.m_strMessage = strText;
			return logInfo;
		}
		
		// TODO: xcode 로그인 경우 처리 필요 
		// 2022-07-13 16:53:56.140062+0900 Telus[29131:5885525] I LinphoneAppDelegate:-[LinphoneAppDelegate pushRegistry:didUpdatePushCredentials:forType:]:1142 appleid = W2TQ6HFG67.com.ipageon.sampleapp
		if (isXcodeLog) {
			// 4 가지 종류가 존재한다.
			//type = 0 - 기본\t13:35:28.586095+0900\tTelus\t[Warning] File = belle_sip_loop.c, Func = belle_sip_main_loop_iterate, Line = 557, Log = source {belle_sip_source_t::keep alive 0x282c00d10} notified revents=8, timeout=30000
			//type = 1 - 10:57:00.524710+0900\t기본\tTelus2_0\tstartRetrySigninAnimation
			//type = 2 - 2023-08-24 10:32:02.418792 +0900\tidentityservicesd\t60\tcalling continuityDidStartScanningForType:Activity\
			//type = 3 - 23:12:30.692476+0900\tkernel\t137712.367490 wlan0.A[268788] setLQM_CONFIG@30278:Setting ECounter update interval to: 1
			stk = new StringTokenizer(strText, TOKEN_TAB, false);

			boolean skipTag = false;
			if (stk.hasMoreElements()) {
				value = stk.nextToken();
				String nextValue = stk.nextToken();

				// message 에 /t 가 존재하는 경우 splitCount 가 4 를 초과한다.
				int type = isLogLVOfXCode(value) ? 0 : (value.split(" ").length > 1 ? 2 : isLogLVOfXCode(nextValue) ? 1 : 3);

				stk = new StringTokenizer(strText, TOKEN_TAB, false);
				value = stk.nextToken();
				
				if (type != 3) {
					type = (value.split(" ").length > 1 ? 2 : (value.contains("+0900") ? 1 : 0));
					if (type == 0) {
						logInfo.m_strLogLV = value;
						logInfo.m_strTime = stk.nextToken();
					} else if (type == 1) {
						logInfo.m_strTime = value;
						logInfo.m_strLogLV = stk.nextToken();
					} else {
						if (value.split(" ").length == 3) {
							logInfo.m_strDate = value.split(" ")[0];
							logInfo.m_strTime = value.split(" ")[1] + value.split(" ")[2];
						} else {
							logInfo.m_strDate = value;
						}
						
						logInfo.m_strTag = stk.nextToken();
						logInfo.m_strPid = stk.nextToken();
						logInfo.m_strPid = logInfo.m_strPid.replaceAll("[^0-9]", "").trim();

						skipTag = true;
					}
				} else /*if (splitCount == 3)*/ {
					logInfo.m_strTime = value;
				}
			}
			
			if (skipTag == false && stk.hasMoreElements())
				logInfo.m_strTag = stk.nextToken();
			if (stk.hasMoreElements()) {
				logInfo.m_strMessage = stk.nextToken(TOKEN_LINEFEED);
				while (stk.hasMoreElements()) {
					logInfo.m_strMessage += stk.nextToken(TOKEN_LINEFEED);
				}
				logInfo.m_strMessage = logInfo.m_strMessage.trim();
				logInfo.m_strMessage = logInfo.m_strMessage.replaceFirst("\\): ", "");
			}
		} else {
			stk = new StringTokenizer(strText, TOKEN_SPACE, false);

			if (stk.hasMoreElements())
				logInfo.m_strDate = stk.nextToken();
			if (stk.hasMoreElements())
				logInfo.m_strDate = logInfo.m_strDate + " " + stk.nextToken();
			if (stk.hasMoreElements()) {
		        logInfo.m_strTime = stk.nextToken();

		        if (isRealTime) {
			        SimpleDateFormat simpleDateFormat = new SimpleDateFormat(" [HH:mm:ss.SSS]");
			        logInfo.m_strTime += simpleDateFormat.format(System.currentTimeMillis());
		        }
			}
			if (stk.hasMoreElements())
				logInfo.m_strTag = stk.nextToken(TOKEN_KERNEL);
			if (stk.hasMoreElements()) {
				logInfo.m_strPid = stk.nextToken(TOKEN_SPACE);
				logInfo.m_strPid = logInfo.m_strPid.replaceAll("[^0-9]", "").trim();
				existPid = (logInfo.m_strPid.length() > 0);
			}
	        if(stk.hasMoreElements()) {
	            logInfo.m_strLogLV = stk.nextToken();
				logInfo.m_strLogLV = logInfo.m_strLogLV.replaceAll("\\<", "");
				logInfo.m_strLogLV = logInfo.m_strLogLV.replaceAll("\\>:", "");
	        }
			if (stk.hasMoreElements()) {
				logInfo.m_strMessage = stk.nextToken(TOKEN_LINEFEED);
				while (stk.hasMoreElements()) {
					logInfo.m_strMessage += stk.nextToken(TOKEN_LINEFEED);
				}
				logInfo.m_strMessage = logInfo.m_strMessage.trim();
				logInfo.m_strMessage = logInfo.m_strMessage.replaceFirst("\\): ", "");
			}
			
			if (existPid == false) {
				logInfo.initValue();
				logInfo.m_strMessage = strText;
				
				if (mPrevLogInfo != null) {
					logInfo.m_strDate = mPrevLogInfo.m_strDate;
					logInfo.m_strTime = mPrevLogInfo.m_strTime;
					logInfo.m_strTag = mPrevLogInfo.m_strTag;
					logInfo.m_strPid = mPrevLogInfo.m_strPid;
					logInfo.m_strLogLV = mPrevLogInfo.m_strLogLV;
				}
			}
		}

		logInfo.m_TextColor = getColor(logInfo);
		
		mPrevLogInfo = logInfo;
		
		return logInfo;
	}	
    
    public LogInfo parseLog(String strText)
    {
        if(isNormal(strText))
            return getNormal(strText);
        else if(isThreadTime(strText))
            return getThreadTime(strText);
        else if(isKernel(strText))
            return getKernel(strText);
        else
        {
            LogInfo logInfo = new LogInfo();
            logInfo.m_strMessage = strText;
            return logInfo;
        }
    }
    
    public LogInfo parseLogForIos(String strText) {
    	return getIOS(strText, false);
    }

    public LogInfo parseLogForIos(String strText, boolean isRealTime) {
    	return getIOS(strText, isRealTime);
    }
    
    public boolean isLogLVOfXCode(String strText) {
        return (strText.equals("기본") || strText.equals("오류") || strText.equals("결함") || strText.equalsIgnoreCase("Notice") || strText.equalsIgnoreCase("Fault") || strText.equalsIgnoreCase("Error"));
    }    
}
