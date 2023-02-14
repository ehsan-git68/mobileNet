package ir.gict.payeshapp;

//import static org.acra.ReportingInteractionMode.NOTIFICATION;
//import static org.acra.ReportingInteractionMode.TOAST;

import android.app.Application;
import android.content.Context;

import org.acra.ACRA;
import org.acra.config.CoreConfigurationBuilder;
import org.acra.config.HttpSenderConfigurationBuilder;
import org.acra.data.StringFormat;

import pl.droidsonroids.gif.BuildConfig;

//import org.acra.ACRA;
//import org.acra.ReportField;
//import org.acra.ReportingInteractionMode;
//import org.acra.annotation.ReportsCrashes;
//import org.acra.config.ACRAConfiguration;
//import org.acra.config.ACRAConfigurationException;
//import org.acra.config.ConfigurationBuilder;

//@ReportsCrashes(
//        formUri = "",
//        mailTo = "ehsan.6889@yahoo.com",
//        customReportContent = {
//                ReportField.APP_VERSION_CODE,
//                ReportField.APP_VERSION_NAME,
//                ReportField.ANDROID_VERSION,
//                ReportField.PHONE_MODEL,
//                ReportField.BRAND,
//                ReportField.CUSTOM_DATA,
//                ReportField.INITIAL_CONFIGURATION,
//                ReportField.CRASH_CONFIGURATION,
//                ReportField.USER_CRASH_DATE,
//                ReportField.STACK_TRACE,
//                ReportField.LOGCAT},
//        resToastText = R.string.action_settings,
//        mode = ReportingInteractionMode.TOAST )
public class PayeshApp extends Application {
    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(base);
        CoreConfigurationBuilder builder = new CoreConfigurationBuilder(this)
                .withBuildConfigClass(BuildConfig.class)
                .withReportFormat(StringFormat.KEY_VALUE_LIST);

        builder.getPluginConfigurationBuilder(HttpSenderConfigurationBuilder.class)
                .withUri("http://gict.ir/api/app_crash_logs")
                .withEnabled(true);

//        builder.getPluginConfigurationBuilder(MailSenderConfigurationBuilder.class)
//                .withMailTo("ahmadi.ehsan07@gmail.com")
//                .withResSubject("موضوعععععع")
//                .withResBody("متنننننن")
//                .withReportAsFile(true)
//                .withReportFileName("crash_report.txt")
//                .withEnabled(true);

        ACRA.DEV_LOGGING = true;

        ACRA.init(this, builder);
    }
}
