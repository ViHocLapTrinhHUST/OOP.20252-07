package circuit.objects.components.interfaces;

public interface Switch extends TerminalTag, HasCustomHitbox {

    public boolean turnSwitch();
    public boolean isClosed();
    public String getCurrentSpritePath();
}
