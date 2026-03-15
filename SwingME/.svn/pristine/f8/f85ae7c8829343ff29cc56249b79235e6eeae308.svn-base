package net.yura.ios;

import org.moe.natj.general.ptr.ConstVoidPtr;
import org.moe.natj.general.ptr.Ptr;
import org.moe.natj.general.ptr.impl.PtrFactory;
import org.moe.natj.objc.ObjCRuntime;
import java.util.HashMap;
import java.util.Map;
import apple.corefoundation.opaque.CFDataRef;
import apple.corefoundation.opaque.CFDictionaryRef;
import apple.corefoundation.opaque.CFStringRef;
import apple.foundation.NSData;
import apple.foundation.NSString;
import apple.foundation.enums.Enums;
import apple.security.c.Security;

/**
 * <a href="https://developer.apple.com/documentation/security/sharing-access-to-keychain-items-among-a-collection-of-apps?language=objc">...</a>
 */
public class KeychainUtil {

    public static boolean delete(String group, String service, String key) {
        // Delete the item
        Map<CFStringRef, Object> deleteQuery = createQuery(group, service, key);
        int deleteResult = Security.SecItemDelete(ObjCRuntime.cast(iOSUtil.toNSDictionary(deleteQuery), CFDictionaryRef.class));
        return deleteResult == apple.security.enums.Enums.errSecSuccess;
    }

    public static boolean save(String group, String service, String key, String value) {
        // save
        Map<CFStringRef, Object> saveQuery = createQuery(group, service, key);
        saveQuery.put(Security.kSecValueData(), NSString.stringWithString(value).dataUsingEncoding(Enums.NSUTF8StringEncoding));
        int saveResult = Security.SecItemAdd(ObjCRuntime.cast(iOSUtil.toNSDictionary(saveQuery), CFDictionaryRef.class), null);
        return saveResult == apple.security.enums.Enums.errSecSuccess;
    }

    public static String load(String group, String service, String key) {
        // read
        Map<CFStringRef, Object> readQuery = createQuery(group, service, key);
        readQuery.put(Security.kSecReturnData(), true);
        Ptr<CFDataRef> result = PtrFactory.newOpaquePtrReference(CFDataRef.class);
        int readResult = Security.SecItemCopyMatching(ObjCRuntime.cast(iOSUtil.toNSDictionary(readQuery), CFDictionaryRef.class), (Ptr<ConstVoidPtr>) (Object) result);
        if (readResult == apple.security.enums.Enums.errSecSuccess) {
            NSData data = ObjCRuntime.cast(result.get(), NSData.class);
            NSString secret = NSString.alloc().initWithDataEncoding(data, Enums.NSUTF8StringEncoding);
            return secret.toString();
        }
        else {
            return null;
        }
    }

    private static Map<CFStringRef, Object> createQuery(String group, String service, String key) {
        // Build a query to identify the item
        Map<CFStringRef, Object> query = new HashMap<>();
        query.put(Security.kSecClass(), Security.kSecClassGenericPassword());
        if (group != null) query.put(Security.kSecAttrAccessGroup(), group);
        if (service != null) query.put(Security.kSecAttrService(), service);
        query.put(Security.kSecAttrAccount(), key);
        return query;
    }
}
