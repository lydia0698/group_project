package view;

import javax.swing.JFormattedTextField;
import javax.swing.JSpinner;
import javax.swing.SwingUtilities;
import java.text.ParseException;
import java.time.LocalDate;
import java.util.concurrent.atomic.AtomicReference;

/** Regression checks for strict purchase-date validation in My Pantry. */
public final class ManagePantryDateValidationTest {

    private ManagePantryDateValidationTest() {
    }

    public static void main(String[] args) throws Exception {
        AtomicReference<Throwable> failure = new AtomicReference<>();

        SwingUtilities.invokeAndWait(() -> {
            try {
                rejectsImpossibleCalendarDate();
                acceptsValidLeapDay();
            } catch (Throwable throwable) {
                failure.set(throwable);
            }
        });

        if (failure.get() != null) {
            throw new AssertionError(
                    "Purchase-date validation regression test failed",
                    failure.get());
        }
        System.out.println("PASS: strict purchase-date validation");
    }

    private static void rejectsImpossibleCalendarDate() {
        JSpinner spinner = ManagePantryView.createDateSpinner();
        JSpinner.DateEditor editor = (JSpinner.DateEditor) spinner.getEditor();
        if (editor.getTextField().getFocusLostBehavior()
                != JFormattedTextField.PERSIST) {
            throw new AssertionError(
                    "Invalid date text must remain visible after focus loss");
        }
        setEditorText(spinner, "2026-02-31");

        try {
            ManagePantryView.readDateSpinner(spinner);
            throw new AssertionError(
                    "2026-02-31 should be rejected, not normalized");
        } catch (ParseException expected) {
            // Expected: February 31 is not a valid calendar date.
        }
    }

    private static void acceptsValidLeapDay() throws ParseException {
        JSpinner spinner = ManagePantryView.createDateSpinner();
        setEditorText(spinner, "2028-02-29");

        LocalDate parsed = ManagePantryView.readDateSpinner(spinner);
        if (!LocalDate.of(2028, 2, 29).equals(parsed)) {
            throw new AssertionError(
                    "Expected 2028-02-29 but received " + parsed);
        }
    }

    private static void setEditorText(JSpinner spinner, String text) {
        JSpinner.DateEditor editor = (JSpinner.DateEditor) spinner.getEditor();
        JFormattedTextField textField = editor.getTextField();
        textField.setText(text);
    }
}
