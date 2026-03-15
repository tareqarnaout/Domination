package net.yura.ios;

import net.yura.mobile.logging.Logger;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.moe.natj.general.ptr.BytePtr;
import org.moe.natj.general.ptr.Ptr;
import org.moe.natj.general.ptr.VoidPtr;
import org.moe.natj.general.ptr.impl.PtrFactory;
import org.moe.natj.objc.ObjCRuntime;
import java.io.InputStream;
import java.io.UnsupportedEncodingException;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import apple.corefoundation.opaque.CFStringRef;
import apple.coregraphics.struct.CGDataProviderSequentialCallbacks;
import apple.foundation.NSArray;
import apple.foundation.NSBundle;
import apple.foundation.NSData;
import apple.foundation.NSDictionary;
import apple.foundation.NSEnumerator;
import apple.foundation.NSError;
import apple.foundation.NSLocale;
import apple.foundation.NSMutableDictionary;
import apple.foundation.NSNumber;
import apple.foundation.NSOperationQueue;
import apple.foundation.NSProcessInfo;
import apple.foundation.NSSet;
import apple.foundation.NSString;
import apple.foundation.NSThread;
import apple.foundation.NSURL;
import apple.foundation.struct.NSOperatingSystemVersion;
import apple.uikit.UIApplication;
import apple.uikit.UIScene;
import apple.uikit.UIScreen;
import apple.uikit.UIWindow;
import apple.uikit.UIWindowScene;

public class iOSUtil {

    public static final NSOperationQueue MAIN_QUEUE = NSOperationQueue.mainQueue();

    public static final NSBundle MAIN_BUNDLE = NSBundle.mainBundle();

    /**
     *  Convert a Java [Map] to [NSDictionary].
     */
    public static <K, V> NSDictionary<K, V> toNSDictionary(Map<K, V> map) {
        NSMutableDictionary dict = NSMutableDictionary.alloc().initWithCapacity(map.size());
        //map.forEach(dict::put);

        for (Map.Entry<K, V> entry : map.entrySet()) {
            dict.put(fixForMapper(entry.getKey()), fixForMapper(entry.getValue()));
        }

        return dict;
    }

    private static Object fixForMapper(Object obj) {
        if (obj instanceof CFStringRef) {
            return ObjCRuntime.cast((CFStringRef) obj, NSString.class);
        }
        if (obj instanceof Boolean) {
            return NSNumber.numberWithBool((Boolean) obj);
        }
        return obj;
    }

    public static byte[] toBytes(NSData data) {
        return data.bytes().getBytePtr().toByteArray((int)data.length());
    }

    public static NSData toNSData(byte[] imgData, int offset, int length) {
        // https://discuss.multi-os-engine.org/t/stream-to-nsdata-and-moe-pointer-magic/306
        BytePtr ptr;
        if (offset == 0 && length == imgData.length) {
            ptr = PtrFactory.newByteArray(imgData);
        } else {
            ptr = PtrFactory.newByteArray(length);
            ptr.copyFrom(imgData, offset, 0, length);
        }
        return NSData.dataWithBytesLength(ptr, length);
    }

    /**
     * WARNING!! NSArray does not allow null items, you must use {@link apple.foundation.NSNull} instead.
     *
     * for converting a collection to a NSArray, just use:
     * <pre>
     *     NSMutableArray<T> stuff = (NSMutableArray<T>)NSMutableArray.arrayWithCapacity(items.size());
     *     stuff.addAll(items);
     *     stuff.add(item);
     * </pre>
     * @see apple.foundation.NSNull#null_objc()
     */
    public static <T> NSArray<T> arrayWithObjects(T... items) {
        if (items.length == 0) {
            return (NSArray<T>)NSArray.array();
        }
        if (items.length == 1) {
            return (NSArray<T>)NSArray.arrayWithObject(items[0]);
        }
        // CRAZY!!! obj-c array creation requires a null terminating list!!
        T firstObj = items[0];
        System.arraycopy(items, 1, items, 0, items.length - 1);
        items[items.length - 1] = null;
        return (NSArray<T>)NSArray.arrayWithObjects(firstObj, (Object[]) items);
    }

    /**
     * The code below will convert the Java String array to native pointers.
     * from: https://github.com/multi-os-engine/moe-samples-java/blob/moe-master/LocalizedString/src/main/java/org/moe/samples/localizedstring/Main.java
     */
    public static Ptr<BytePtr> toPtr(String[] args) {
        @SuppressWarnings("unchecked") Ptr<BytePtr> argsPtr = (Ptr<BytePtr>) PtrFactory.newPointerPtr(Byte
                .class, 2, args.length, true, false);
        Ptr<BytePtr> argsPtrIt = argsPtr;
        for (String arg : args) {
            final byte[] bytes;
            try {
                bytes = arg.getBytes("UTF-8");
            } catch (UnsupportedEncodingException e) {
                throw new RuntimeException(e);
            }
            final BytePtr ptr = PtrFactory.newWeakByteArray(bytes.length + 1);
            ptr.copyFrom(bytes);
            argsPtrIt.set(ptr);
            argsPtrIt = (Ptr<BytePtr>) argsPtrIt.ofs(1);
        }
        return argsPtr;
    }

    public static CGDataProviderSequentialCallbacks getDataProvider(final InputStream input) {

        CGDataProviderSequentialCallbacks dataProvider = new CGDataProviderSequentialCallbacks();
        dataProvider.setGetBytes(new CGDataProviderSequentialCallbacks.Function_getBytes() {
            private byte[] bytes;
            @Override
            public long call_getBytes(@Nullable VoidPtr info, @NotNull VoidPtr buffer, long count) {
                if (bytes == null || bytes.length < count) {
                    bytes = new byte[(int) count];
                }
                try {
                    int size = input.read(bytes, 0, (int)count);
                    if (size == -1) { // end of stream
                        return 0L;
                    }
                    buffer.getBytePtr().copyFrom(bytes, 0, size);
                    return size;
                } catch (Exception ex) {
                    ex.printStackTrace();
                    return 0L;
                }
            }
        });
        dataProvider.setReleaseInfo(new CGDataProviderSequentialCallbacks.Function_releaseInfo() {
            @Override
            public void call_releaseInfo(@Nullable VoidPtr info) {
                try {
                    input.close();
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        });
        dataProvider.setSkipForward(new CGDataProviderSequentialCallbacks.Function_skipForward() {
            @Override
            public long call_skipForward(@Nullable VoidPtr info, long count) {
                try {
                    return input.skip(count);
                } catch (Exception e) {
                    e.printStackTrace();
                    return 0L;
                }
            }
        });
        return dataProvider;
    }

    public static Locale toLocale(NSLocale iOSlocale) {
/* test locale conversion method is actually correct
        java.util.List<String> iosLocales = NSLocale.availableLocaleIdentifiers();
        java.util.List<Locale> javaLocales = Arrays.asList(Locale.getAvailableLocales());
        for (String locale : iosLocales) {
            Locale test = Locale.forLanguageTag(locale.replace('_','-'));
            if (!javaLocales.contains(test)) {
                throw new RuntimeException("fail for " + locale);
            }
        }
*/
        String locale = iOSlocale.localeIdentifier();
        return Locale.forLanguageTag(locale.replace('_','-'));
    }

    public static void callOnMainThread(Runnable thing) {
        if (NSThread.isMainThread_static()) {
            thing.run();
        }
        else {
/*
            Globals.dispatch_async(Globals.dispatch_get_main_queue(), new Globals.Block_dispatch_async() {
                @Override
                public void call_dispatch_async() {
                    thing.run();
                }
            });
*/
            MAIN_QUEUE.addOperationWithBlock(new NSOperationQueue.Block_addOperationWithBlock() {
                @Override
                public void call_addOperationWithBlock() {
                    try {
                        thing.run();
                    }
                    catch (Throwable th) {
                        Logger.warn("error in callOnMainThread: " + thing, th);
                    }
                }
            });
        }
    }

    /**
     * @deprecated this method causes crash because of MOE bug: https://github.com/multi-os-engine/multi-os-engine/issues/189
     */
    @Deprecated
    public static NSString toNSString(String str) {
        if (str.isEmpty()) {
            return NSString.string();
        }

        try {
            // these methods will return either a NSString, or if it is 10 chars or longer then NSMutableString
            // NSString.alloc().initWithString(str)
            return NSString.stringWithString(str);
        }
        catch (RuntimeException ex) {
            // ios does not like (throws exception on some devices) strings with misplaced HighSurrogate
            // org.moe.natj.objc.ObjCException: *** -[NSPlaceholderString initWithString:]: nil argument
            // this can happen when we are inserting text and we send the high surrogate first as a key event.
            System.err.println("error in toNSString >" + str + "< length=" + str.length() + " chars=" + escapeUnicode(str));
            throw ex;
        }
    }

    private static String escapeUnicode(String text) {
        final StringBuilder out = new StringBuilder();
        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);
            out.append("\\u").append(String.format("%04x", (int)ch));
        }
        return out.toString();
    }

    public static final String PROTOCOL_ASSET = "file:///android_asset/";

    public static NSURL toNSURL(String url) {
        if (url.startsWith(PROTOCOL_ASSET)) {
            int dot = url.lastIndexOf('.');
            int slash = url.lastIndexOf('/');
            String ext = url.substring(dot + 1);
            String name = url.substring(slash + 1, dot);

            NSURL nsUrl;

            if (slash > PROTOCOL_ASSET.length()) {
                String path = url.substring(PROTOCOL_ASSET.length(), slash);
                nsUrl = iOSUtil.MAIN_BUNDLE.URLForResourceWithExtensionSubdirectory(name, ext, path);
            } else {
                nsUrl = iOSUtil.MAIN_BUNDLE.URLForResourceWithExtension(name, ext);
            }

            if (nsUrl == null) {
                throw new IllegalArgumentException("can not find resource for " + url);
            }
            return nsUrl;
        }
        else {
            return NSURL.URLWithString(url);
        }
    }

    public static <T> Iterable<T> asIterable(NSSet<T> set) {
        return new Iterable<T>() {
            @Override
            public Iterator<T> iterator() {
                NSEnumerator<T> enumerator = set.objectEnumerator();
                return new Iterator<T>() {
                    T current = enumerator.nextObject();
                    @Override
                    public boolean hasNext() {
                        return current != null;
                    }
                    @Override
                    public T next() {
                        T result = current;
                        current = enumerator.nextObject();
                        return result;
                    }
                };
            }
        };
    }

    /**
     * WARNING! connectedScenes() must be called from UI Thread
     */
    public static UIScreen getMainUIScreen() {
        if (NSProcessInfo.processInfo().isOperatingSystemAtLeastVersion(new NSOperatingSystemVersion(13, 0, 0))) {
            NSSet<? extends UIScene> connectedScenes = UIApplication.sharedApplication().connectedScenes();
            if (connectedScenes.count() > 1) {
                Logger.warn("more then 1 connected scenes: " + connectedScenes);
            }
            for (UIScene scene : asIterable(connectedScenes)) {
                if (scene instanceof UIWindowScene) {
                    UIWindowScene windowScene = (UIWindowScene)scene;
                    // TODO a scene has an activationState(), it can be any of UISceneActivationState
                    return windowScene.screen();
                }
            }
            Logger.warn("unable to find main scene! " + connectedScenes, new Exception());
        }
        return UIScreen.mainScreen();
    }

    /**
     * WARNING! connectedScenes() must be called from UI Thread
     */
    public static UIWindow getKeyUIWindow() {
        if (NSProcessInfo.processInfo().isOperatingSystemAtLeastVersion(new NSOperatingSystemVersion(15, 0, 0))) {
            NSSet<? extends UIScene> connectedScenes = UIApplication.sharedApplication().connectedScenes();
            if (connectedScenes.count() > 1) {
                Logger.warn("more then 1 connected scenes: " + connectedScenes);
            }
            for (UIScene scene : asIterable(connectedScenes)) {
                if (scene instanceof UIWindowScene) {
                    UIWindowScene windowScene = (UIWindowScene)scene;
                    // TODO a scene has an activationState(), it can be any of UISceneActivationState
                    return windowScene.keyWindow();
                }
            }
            Logger.warn("unable to find main scene! " + connectedScenes, new Exception());
        }
        return UIApplication.sharedApplication().keyWindow();
    }

    public static <R> R invokeChecked(Function<Ptr<NSError>, R> method) throws Exception {
        Ptr<NSError> outError = PtrFactory.newObjectReference(NSError.class);
        R result = method.apply(outError);
        if (outError.get() != null) {
            throw new Exception("Error: " + outError.get());
        }
        return result;
    }
}
