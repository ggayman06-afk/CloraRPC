#define DISCORDPP_IMPLEMENTATION
#include "discordpp.h"

#include <jni.h>
#include <memory>
#include <string>

// All entry points and SDK callbacks run on the Android main thread.
namespace {
std::shared_ptr<discordpp::Client> client;
JavaVM *vm = nullptr;

std::string str(JNIEnv *env, jbyteArray bytes) {
    std::string out(env->GetArrayLength(bytes), '\0');
    env->GetByteArrayRegion(bytes, 0, out.size(), reinterpret_cast<jbyte *>(&out[0]));
    return out;
}

void report(jobject callback, bool ok, const std::string &message) {
    JNIEnv *env = nullptr;
    if (vm->GetEnv(reinterpret_cast<void **>(&env), JNI_VERSION_1_6) != JNI_OK) return;
    jclass cls = env->GetObjectClass(callback);
    jmethodID method = env->GetMethodID(cls, "onResult", "(Z[B)V");
    jbyteArray bytes = env->NewByteArray(message.size());
    env->SetByteArrayRegion(bytes, 0, message.size(), reinterpret_cast<const jbyte *>(message.data()));
    env->CallVoidMethod(callback, method, static_cast<jboolean>(ok), bytes);
    env->DeleteLocalRef(bytes);
    env->DeleteLocalRef(cls);
}
}  // namespace

extern "C" JNIEXPORT void JNICALL Java_com_clora_rpc_discord_NativeBridge_update(
    JNIEnv *env, jobject, jlong appId, jint type, jbyteArray name, jbyteArray details, jbyteArray state,
    jbyteArray largeImage, jbyteArray smallImage, jlong start, jlong end, jobject callback) {
    env->GetJavaVM(&vm);
    if (!client) client = std::make_shared<discordpp::Client>();
    client->SetApplicationId(static_cast<uint64_t>(appId));

    discordpp::Activity activity;
    // Order matches the Kotlin ActivityType enum.
    activity.SetType(type == 1 ? discordpp::ActivityTypes::Watching
                     : type == 2 ? discordpp::ActivityTypes::Listening
                                 : discordpp::ActivityTypes::Playing);
    activity.SetName(str(env, name));
    if (auto v = str(env, details); !v.empty()) activity.SetDetails(v);
    if (auto v = str(env, state); !v.empty()) activity.SetState(v);

    auto large = str(env, largeImage);
    auto small = str(env, smallImage);
    if (!large.empty() || !small.empty()) {
        discordpp::ActivityAssets assets;
        if (!large.empty()) assets.SetLargeImage(large);
        if (!small.empty()) assets.SetSmallImage(small);
        activity.SetAssets(assets);
    }
    if (start > 0 || end > 0) {
        discordpp::ActivityTimestamps timestamps;
        if (start > 0) timestamps.SetStart(static_cast<uint64_t>(start));
        if (end > 0) timestamps.SetEnd(static_cast<uint64_t>(end));
        activity.SetTimestamps(timestamps);
    }

    // Released by the shared_ptr deleter even if the SDK drops the callback.
    JavaVM *javaVm = vm;
    std::shared_ptr<_jobject> ref(env->NewGlobalRef(callback), [javaVm](jobject object) {
        JNIEnv *e = nullptr;
        if (javaVm->GetEnv(reinterpret_cast<void **>(&e), JNI_VERSION_1_6) == JNI_OK) e->DeleteGlobalRef(object);
    });
    client->UpdateRichPresence(activity, [ref](const discordpp::ClientResult &result) {
        report(ref.get(), result.Successful(), result.Successful() ? "" : result.ToString());
    });
}

extern "C" JNIEXPORT void JNICALL Java_com_clora_rpc_discord_NativeBridge_clear(JNIEnv *, jobject) {
    if (client) client->ClearRichPresence();
}

extern "C" JNIEXPORT void JNICALL Java_com_clora_rpc_discord_NativeBridge_runCallbacks(JNIEnv *, jobject) {
    discordpp::RunCallbacks();
}
