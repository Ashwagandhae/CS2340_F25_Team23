package com.example.sprintproject;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;

import android.content.Context;

import com.example.sprintproject.models.Notifiable;
import com.example.sprintproject.models.NotificationData;
import com.example.sprintproject.models.NotificationDecorator;

import org.junit.Test;

public class NotificationUtilsTest {

    @Test
    public void notificationData_gettersReturnValues() {
        NotificationData data = new NotificationData(
                "n1",
                "Hello",
                "Body text",
                NotificationData.Type.GENERIC,
                "Action",
                null);

        assertEquals("n1", data.getId());
        assertEquals("Hello", data.getTitle());
        assertEquals("Body text", data.getMessage());
        assertEquals(NotificationData.Type.GENERIC, data.getType());
        assertEquals("Action", data.getActionLabel());
        assertNull(data.getActionCallback());
    }

    @Test
    public void notificationDecorator_passThroughsInnerData() {
        NotificationData inner = new NotificationData(
                "x",
                "T",
                "M",
                NotificationData.Type.GENERIC,
                null,
                null);

        Notifiable n = new Notifiable() {
            @Override
            public NotificationData toNotificationData(Context ctx) {
                return inner;
            }
        };

        NotificationDecorator decorator = new NotificationDecorator(n) {
        };

        NotificationData out = decorator.toNotificationData(null);

        assertSame(inner, out);
        assertEquals("x", out.getId());
    }
}