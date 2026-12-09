package com.lifecanvas.android;

import android.graphics.Bitmap;
import android.os.SystemClock;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import org.junit.Test;
import org.junit.runner.RunWith;
import java.io.File;
import java.io.FileOutputStream;
import java.util.HashSet;
import java.util.Locale;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class NativeScreensTest {
    @Test public void captureThirtyNativeScreens() throws Exception {
        var instrumentation=InstrumentationRegistry.getInstrumentation();
        File dir=instrumentation.getTargetContext().getExternalFilesDir("gallery");
        assertNotNull(dir);assertTrue(dir.isDirectory()||dir.mkdirs());
        assertEquals(30,ScreenCatalogActivity.SCREENS.length);
        HashSet<String> titles=new HashSet<>();
        try(ActivityScenario<ScreenCatalogActivity> scenario=ActivityScenario.launch(ScreenCatalogActivity.class)){
            for(int i=0;i<30;i++){
                final int index=i;String[] row=ScreenCatalogActivity.SCREENS[i];
                assertTrue(titles.add(row[1]));
                scenario.onActivity(a->{a.showScreen(index);assertEquals(row[1],a.titleForTest());});
                instrumentation.waitForIdleSync();SystemClock.sleep(400);
                Bitmap bitmap=instrumentation.getUiAutomation().takeScreenshot();assertNotNull(bitmap);
                String name=String.format(Locale.ROOT,"native-%02d-%s.png",i+1,row[1].toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+","-"));
                try(FileOutputStream out=new FileOutputStream(new File(dir,name))){assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG,100,out));}finally{bitmap.recycle();}
            }
        }
    }
}
