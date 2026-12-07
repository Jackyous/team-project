package view;

import use_case.gamble.GambleOutputData;
import javax.swing.Icon;
import java.io.IOException;

@FunctionalInterface
public interface GambleImageLoader {
    Icon load(GambleOutputData output) throws IOException;
}
