package com.sarddo.bag_beaver;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import java.awt.Desktop;
import java.io.IOException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;

import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.boot.web.server.context.WebServerApplicationContext;
import org.springframework.context.event.EventListener;

@SpringBootApplication
public class BagBeaverApplication {

	private static Path findDatabaseFile() {
		String command = ProcessHandle.current().info().command()
				.orElseThrow(() -> new IllegalStateException(
						"Cannot determine the application location"));

		Path directory = Path.of(command).toAbsolutePath().normalize().getParent();

		while (directory != null) {
			if (Files.isDirectory(directory.resolve("app"))
					&& Files.isDirectory(directory.resolve("runtime"))) {
				return directory.resolve("mibase.db");
			}
			directory = directory.getParent();
		}

		return Path.of("mibase.db").toAbsolutePath().normalize();
	}

	public static void main(String[] args) {
		Path dbFile = findDatabaseFile();
		String sqliteUrl = "jdbc:sqlite:" +
				dbFile.toAbsolutePath().toString().replace('\\', '/');

		System.setProperty("spring.datasource.url", sqliteUrl);

		SpringApplication.run(BagBeaverApplication.class, args);
	}

	@EventListener(ApplicationReadyEvent.class)
	public void openBrowser(ApplicationReadyEvent event) {
		if (!Boolean.getBoolean("bagbeaver.open-browser")) {
			return;
		}

		var context = (WebServerApplicationContext) event.getApplicationContext();
		URI address = URI.create("http://localhost:" + Objects.requireNonNull(context.getWebServer()).getPort());

		if (!Desktop.isDesktopSupported()) {
			System.err.println("Open Bag Beaver at " + address);
			return;
		}

		try {
			Desktop.getDesktop().browse(address);
		} catch (IOException e) {
			System.err.println("Could not open " + address + ": " + e.getMessage());
		}
	}
}
