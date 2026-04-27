package com.finexcore.fcls.usc.config;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FileStorageConfig {

	@Value("${file.storage.location}")
	private String fileStorageLocation;

	@Bean
	public Path fileStoragePath() {
		Path path = Paths.get(fileStorageLocation).toAbsolutePath().normalize();
		try {
			Files.createDirectories(path);
		} catch (Exception ex) {
			throw new RuntimeException("Could not create the directory where the uploaded files will be stored.", ex);
		}
		return path;
	}
}