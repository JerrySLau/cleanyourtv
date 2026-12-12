package com.gathin.tvhome;

import org.junit.Test;

import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.fail;

/** A vendor source-panel service is started as before; only a cold-start refusal retries in the foreground. */
public class SourcePanelServiceTest {

    @Test public void plainStartIsUsedWhenItWorks() {
        AtomicInteger foreground = new AtomicInteger();
        String r = MainActivity.startWithColdFallback(() -> "svc", () -> { foreground.incrementAndGet(); return "fg"; });
        assertEquals("svc", r);
        assertEquals(0, foreground.get());
    }

    @Test public void noSuchServiceStaysNullAndDoesNotRetry() {
        AtomicInteger foreground = new AtomicInteger();
        String r = MainActivity.startWithColdFallback(() -> null, () -> { foreground.incrementAndGet(); return "fg"; });
        assertNull(r);
        assertEquals(0, foreground.get());
    }

    @Test public void coldStartRefusalRetriesInTheForeground() {
        String r = MainActivity.startWithColdFallback(() -> { throw new IllegalStateException("cold"); }, () -> "fg");
        assertEquals("fg", r);
    }

    @Test public void otherFailuresAreNotRetried() {
        try {
            MainActivity.startWithColdFallback(() -> { throw new SecurityException("denied"); }, () -> "fg");
            fail("expected SecurityException");
        } catch (SecurityException expected) {
        }
    }

    @Test public void foregroundFailurePropagatesToTheCaller() {
        try {
            MainActivity.startWithColdFallback(() -> { throw new IllegalStateException("cold"); },
                    () -> { throw new IllegalStateException("fg"); });
            fail("expected IllegalStateException");
        } catch (IllegalStateException expected) {
        }
    }
}
