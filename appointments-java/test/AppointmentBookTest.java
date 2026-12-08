import java.time.LocalDateTime;

public class AppointmentBookTest {
    private static void check(boolean ok, String label) {
        if (!ok) throw new AssertionError(label);
        System.out.println("ok - " + label);
    }

    private static boolean throwsType(Class<? extends Exception> type, Runnable action) {
        try {
            action.run();
        } catch (Exception e) {
            return type.isInstance(e);
        }
        return false;
    }

    public static void main(String[] args) {
        var book = new AppointmentBook();
        var nine = LocalDateTime.of(2027, 1, 4, 9, 0);
        var first = book.book("Dr. Rojas", "Ana", nine, 30);

        check(throwsType(AppointmentBook.ConflictException.class,
                () -> book.book("dr. rojas", "Luis", nine.plusMinutes(15), 30)), "rejects overlapping times");
        book.book("Dr. Rojas", "Luis", nine.plusMinutes(30), 30);
        check(book.list().size() == 2, "allows back to back appointments");
        book.book("Dr. Vega", "Eva", nine, 30);
        check(book.list().size() == 3, "different professionals do not conflict");
        check(throwsType(IllegalArgumentException.class, () -> book.book("", "Ana", nine, 30)), "validates required fields");
        check(book.cancel(first.id()) && !book.cancel(first.id()), "cancels only once");
    }
}
