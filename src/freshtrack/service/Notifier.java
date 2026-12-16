package freshtrack.service;

/** Where alert text goes: console now, WhatsApp (Twilio/Meta) later. */
public interface Notifier {
    void send(String message);
}
