public class Message {
    public String name;
    public String message;
    public boolean exit;

    Message(String _name, String _message) {
        exit = false;
        name = _name;
        message = _message;
    }

    Message(String _name, boolean _exit) {
        exit = _exit;
        message = "";
        name = _name;
    }
}
