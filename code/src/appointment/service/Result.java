package appointment.service;

public record Result(boolean ok, String message) {
    public static Result success(String msg) { return new Result(true, msg); }
    public static Result fail(String msg)    { return new Result(false, msg); }
}