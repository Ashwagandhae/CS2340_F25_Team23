package com.example.sprintproject;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import com.example.sprintproject.models.NotificationData;
import com.example.sprintproject.models.NotificationWrapper;
import com.example.sprintproject.models.UrgencyDecorator;

import org.junit.Test;

public class NotificationDecoratorTest {

    @Test
    public void notificationWrapper_returnsSameData() {
        NotificationData data = new NotificationData(
            "id-1",
            "Title",
            "Message body",
            NotificationData.Type.GENERIC,
            null,
            null);

        NotificationWrapper wrapper = new NotificationWrapper(data);
        NotificationData out = wrapper.toNotificationData(null);

        assertNotNull(out);
        assertEquals("id-1", out.getId());
        assertEquals("Title", out.getTitle());
        assertEquals("Message body", out.getMessage());
        assertEquals(NotificationData.Type.GENERIC, out.getType());
    }

    @Test
    public void urgencyDecorator_modifiesTitleAndMessage() {
        NotificationData base = new NotificationData(
            "b1",
            "Budget Warning",
            "You are nearing your budget",
            NotificationData.Type.BUDGET_WARNING,
            "View",
            null);

        NotificationWrapper wrapper = new NotificationWrapper(base);
        UrgencyDecorator decorated = new UrgencyDecorator(wrapper);

        NotificationData out = decorated.toNotificationData(null);

        assertNotNull(out);
        assertTrue(out.getTitle().startsWith("⚠️ "));
        assertTrue(out.getMessage().contains("This is important — please review your budget."));
        // ensure original id and type preserved
        assertEquals("b1", out.getId());
        assertEquals(NotificationData.Type.BUDGET_WARNING, out.getType());
    }
}
