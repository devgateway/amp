package org.dgfoundation.amp.onepager;

import org.apache.wicket.Application;
import org.apache.wicket.RuntimeConfigurationType;
import org.apache.wicket.ThreadContext;
import org.apache.wicket.markup.head.IHeaderResponse;
import org.apache.wicket.markup.head.ResourceAggregator;
import org.apache.wicket.markup.head.internal.HeaderResponse;
import org.apache.wicket.markup.html.DecoratingHeaderResponse;
import org.apache.wicket.protocol.http.mock.MockServletContext;
import org.apache.wicket.request.Response;
import org.apache.wicket.resource.JQueryResourceReference;
import org.apache.wicket.response.StringResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Checks the settings that keep the activity form working on the defaults of Wicket 9. */
public class OnePagerAppTest {

    private Application previousApplication;
    private OnePagerApp app;

    @BeforeEach
    public void setUp() {
        // WicketTester would open a session, which needs the database
        previousApplication = ThreadContext.getApplication();
        app = new OnePagerApp();
        app.setName("one-pager-test-" + UUID.randomUUID());
        app.setConfigurationType(RuntimeConfigurationType.DEPLOYMENT);
        app.setServletContext(new MockServletContext(app, null));
        ThreadContext.setApplication(app);
        app.initApplication();
    }

    @AfterEach
    public void tearDown() {
        try {
            app.internalDestroy();
        } finally {
            ThreadContext.setApplication(previousApplication);
        }
    }

    @Test
    public void wicketSendsNoSecurityPolicyOfItsOwn() {
        assertFalse(app.getCspSettings().isEnabled());
    }

    @Test
    public void popupsCanReachTheActivityForm() {
        assertFalse(app.getSecuritySettings().getCrossOriginOpenerPolicyConfiguration().isEnabled());
        assertFalse(app.getSecuritySettings().getCrossOriginEmbedderPolicyConfiguration().isEnabled());
    }

    @Test
    public void jQueryStaysOnVersion1() {
        assertSame(JQueryResourceReference.getV1(), app.getJavaScriptLibrarySettings().getJQueryReference());
    }

    @Test
    public void headerItemsAreStillAggregated() throws Exception {
        IHeaderResponse decorated = app.decorateHeaderResponse(new HeaderResponse() {
            @Override
            protected Response getRealResponse() {
                return new StringResponse();
            }
        });
        assertTrue(decorated instanceof DecoratingHeaderResponse);
        Field field = DecoratingHeaderResponse.class.getDeclaredField("realResponse");
        field.setAccessible(true);
        assertTrue(field.get(decorated) instanceof ResourceAggregator);
    }
}
