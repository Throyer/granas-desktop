package com.github.throyer;

import static javax.swing.SwingUtilities.invokeLater;
import static javax.swing.UIManager.getSystemLookAndFeelClassName;
import static javax.swing.UIManager.setLookAndFeel;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import com.github.throyer.ui.Home;

import lombok.RequiredArgsConstructor;

@SpringBootApplication
@RequiredArgsConstructor
public class Main implements CommandLineRunner {
  private final Home home;

  public static void main(String[] args) {
    try {
      setLookAndFeel(getSystemLookAndFeelClassName());
    } catch (Exception exception) {
      exception.printStackTrace();
    }

    System.setProperty("org.jooq.no-logo", "true");
    System.setProperty("java.awt.headless", "false");

    var context = SpringApplication.run(Main.class, args);

    invokeLater(() -> {
      Runtime.getRuntime().addShutdownHook(new Thread(() -> {
        context.close();
      }));
    });
  }

  @Override
  public void run(String... args) throws Exception {
    invokeLater(() -> {
      home.initializeUI();
    });
  }
}
