package com.gcq.loginpageuniverse;

import android.content.Context;
import com.cloudinary.android.MediaManager;
import java.util.HashMap;
import java.util.Map;

public class CloudinaryHelper {
    private static boolean initialized = false;

    public static void initCloudinary(Context context) {
        if (initialized) return; // Prevent multiple initializations

        Map<String, Object> config = new HashMap<>();
        config.put("cloud_name", "de3u913ml"); // Replace with your Cloudinary Cloud Name
        config.put("api_key", "921865348687123");       // Replace with your Cloudinary API Key
        config.put("api_secret", "CwfiCrAlzxEY5VnkSgPVhsA3ZGE"); // Replace with your Cloudinary API Secret (Not needed on Android)
        config.put("secure", true);

        MediaManager.init(context, config);
        initialized = true;
    }
}
