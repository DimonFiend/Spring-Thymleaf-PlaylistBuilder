package Ilya_Dima.ex4.utils;

import lombok.Getter;
import lombok.Setter;

/**
 * Helper class to handle data for a bootstrap toast.
 */
@Getter
@Setter
public class ToastMessage {
    private String message;
    private boolean show;

    public ToastMessage(String message, boolean show) {
        this.message = message;
        this.show = show;
    }
}
