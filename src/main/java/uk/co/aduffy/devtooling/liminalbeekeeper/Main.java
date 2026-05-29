package uk.co.aduffy.devtooling.liminalbeekeeper;

import java.awt.SplashScreen;
import java.io.IOException;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.databind.JsonMappingException;

import uk.co.aduffy.devtooling.liminalbeekeeper.application.config.ApplicationProperties;
import uk.co.aduffy.devtooling.liminalbeekeeper.ui.swing.ApplicationView;
import uk.co.aduffy.devtooling.liminalbeekeeper.ui.swing.icons.FontAwesomeFonts;

public class Main {
    public static void main(String[] args) {
        try {
            ApplicationProperties.initialise();

            // Always launch Swing applications on the Event Dispatch Thread
            SwingUtilities.invokeLater(Main::createAndShowGUI);
        } catch (JsonParseException e) {
            e.printStackTrace();
        } catch (JsonMappingException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        } 
    }

    private static void createAndShowGUI() {
        FontAwesomeFonts.ensureLoaded();

        // Create the frame
        JFrame frame = new JFrame("Liminal Beekeeper");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        frame.getContentPane().add(new ApplicationView());

        // Set frame size and make it visible
        // frame.setSize(300, 200);
        frame.pack();
        frame.setLocationRelativeTo(null); // center on screen
        frame.setVisible(true);

        // Close the Java splash screen once the main UI is visible
        SplashScreen splash = SplashScreen.getSplashScreen();
        if (splash != null) {
            splash.close();
        }
    }
}
