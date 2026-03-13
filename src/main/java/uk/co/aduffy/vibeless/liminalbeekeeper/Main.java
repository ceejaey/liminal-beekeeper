package uk.co.aduffy.vibeless.liminalbeekeeper;

import java.io.IOException;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.databind.JsonMappingException;

import uk.co.aduffy.vibeless.liminalbeekeeper.application.config.ApplicationProperties;
import uk.co.aduffy.vibeless.liminalbeekeeper.ui.swing.ApplicationView;

public class Main {

    public static void main(String[] args) {
        try {
            ApplicationProperties.initialise();


            // Always launch Swing applications on the Event Dispatch Thread
            SwingUtilities.invokeLater(() -> createAndShowGUI());
        } catch (JsonParseException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        } catch (JsonMappingException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        } catch (IOException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }


    }

    private static void createAndShowGUI() {
        // Create the frame
        JFrame frame = new JFrame("Hello Beekeeper");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        frame.getContentPane().add(new ApplicationView());

        // Set frame size and make it visible
        frame.setSize(300, 200);
        frame.setLocationRelativeTo(null); // center on screen
        frame.setVisible(true);
    }
}
