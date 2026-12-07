package view;

import java.io.IOException;
import javax.swing.Icon;
import use_case.gamble.GambleOutputData;

/** Loads an icon for a completed gambling result. */
@FunctionalInterface
public interface GambleImageLoader {
  Icon load(GambleOutputData output) throws IOException;
}
