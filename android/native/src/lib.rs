use jni::objects::{JClass, JString};
use jni::sys::jstring;
use jni::JNIEnv;

/// Native Android entry bridge. The Android Activity is intentionally a thin host;
/// launcher logic and UI will be moved behind this boundary in subsequent port steps.
#[unsafe(no_mangle)]
pub extern "system" fn Java_org_blazeclient_android_MainActivity_nativeStatus(
    mut env: JNIEnv,
    _class: JClass,
) -> jstring {
    let status = "Blaze Client Rust engine loaded. Full launcher integration is in progress.";
    let output: JString = env
        .new_string(status)
        .expect("could not allocate Java status string");
    output.into_raw()
}
