plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false

    //google services cradle plugin
    id("com.google.gms.google-services") version "4.6.0" apply false
}
