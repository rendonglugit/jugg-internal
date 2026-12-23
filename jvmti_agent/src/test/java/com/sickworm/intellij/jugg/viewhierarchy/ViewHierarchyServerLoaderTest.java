package com.sickworm.intellij.jugg.viewhierarchy;

import android.content.Context;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.Mockito;

public class ViewHierarchyServerLoaderTest {
    @Test public void localOnlyEditionDoesNotStartInspection() {
        Context context = Mockito.mock(Context.class);
        ViewHierarchyServerLoader.init(context);
        ViewHierarchyServerLoader.init(null);
        Assert.assertFalse(ViewHierarchyServer.start(context));
        Mockito.verifyNoInteractions(context);
    }
}
