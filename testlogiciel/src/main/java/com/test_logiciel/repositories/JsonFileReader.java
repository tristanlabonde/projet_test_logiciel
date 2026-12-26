package com.test_logiciel.repositories;

import java.io.IOException;
import java.nio.file.Path;

@FunctionalInterface
public interface JsonFileReader {

    String read(Path filePath) throws IOException;
}