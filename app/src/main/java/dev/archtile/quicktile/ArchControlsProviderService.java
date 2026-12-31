package dev.archtile.quicktile;

import android.app.PendingIntent;
import android.content.Intent;
import android.graphics.drawable.Icon;
import android.service.controls.Control;
import android.service.controls.ControlsProviderService;
import android.service.controls.DeviceTypes;
import android.service.controls.actions.CommandAction;
import android.service.controls.actions.ControlAction;
import android.service.controls.templates.StatelessTemplate;

import java.util.List;
import java.util.concurrent.Flow;
import java.util.function.Consumer;

public class ArchControlsProviderService extends ControlsProviderService {
    private static final String CONTROL_ID = "arch-linux-desktop";
    private static final String TEMPLATE_ID = "arch-linux-launch";

    @Override
    public Flow.Publisher<Control> createPublisherForAllAvailable() {
        return publisher(createAvailableControl());
    }

    @Override
    public Flow.Publisher<Control> createPublisherFor(List<String> controlIds) {
        if (controlIds != null && controlIds.contains(CONTROL_ID)) {
            return publisher(createActiveControl());
        }
        return publisher(null);
    }

    @Override
    public void performControlAction(
            String controlId,
            ControlAction action,
            Consumer<Integer> response) {
        response.accept(ControlAction.RESPONSE_OK);

        if (CONTROL_ID.equals(controlId) && action instanceof CommandAction) {
            sendBroadcast(new Intent(this, ArchControlActionReceiver.class));
        }
    }

    private Control createAvailableControl() {
        return new Control.StatelessBuilder(CONTROL_ID, panelPendingIntent())
                .setTitle("Arch Linux")
                .setSubtitle("Desktop · i3wm")
                .setCustomIcon(archIcon())
                .setDeviceType(DeviceTypes.TYPE_UNKNOWN)
                .build();
    }

    private Control createActiveControl() {
        return new Control.StatefulBuilder(CONTROL_ID, panelPendingIntent())
                .setTitle("Arch Linux")
                .setSubtitle("Desktop · i3wm")
                .setCustomIcon(archIcon())
                .setDeviceType(DeviceTypes.TYPE_UNKNOWN)
                .setStatus(Control.STATUS_OK)
                .setControlTemplate(new StatelessTemplate(TEMPLATE_ID))
                .build();
    }

    private Icon archIcon() {
        return Icon.createWithResource(this, R.drawable.ic_arch_mark);
    }

    private PendingIntent panelPendingIntent() {
        Intent intent = new Intent(this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);

        return PendingIntent.getActivity(
                this,
                4101,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
    }

    private Flow.Publisher<Control> publisher(Control control) {
        return subscriber -> subscriber.onSubscribe(new Flow.Subscription() {
            private boolean cancelled;
            private boolean sent;

            @Override
            public void request(long count) {
                if (cancelled || sent) return;

                if (count <= 0) {
                    sent = true;
                    subscriber.onError(new IllegalArgumentException("Request count must be positive"));
                    return;
                }

                sent = true;
                if (control != null) {
                    subscriber.onNext(control);
                }
                subscriber.onComplete();
            }

            @Override
            public void cancel() {
                cancelled = true;
            }
        });
    }
}
