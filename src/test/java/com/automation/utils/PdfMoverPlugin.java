package com.automation.utils;

import io.cucumber.plugin.ConcurrentEventListener;
import io.cucumber.plugin.event.EventPublisher;
import io.cucumber.plugin.event.TestRunFinished;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;

public class PdfMoverPlugin implements ConcurrentEventListener {

    private static final Logger logger = LoggerFactory.getLogger(PdfMoverPlugin.class);

    private static final String PDF_SOURCE = "src/test/resources/test-results";
    private static final String PDF_TARGET = "test-results";

    @Override
    public void setEventPublisher(EventPublisher publisher) {
        publisher.registerHandlerFor(TestRunFinished.class, event -> movePdfs());
    }

    private void movePdfs() {
        Path source = Paths.get(PDF_SOURCE);
        Path target = Paths.get(PDF_TARGET);

        if (!Files.exists(source)) {
            return;
        }

        try {
            final int[] count = {0};
            Files.walkFileTree(source, new SimpleFileVisitor<>() {
                @Override
                public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
                    if (file.toString().endsWith(".pdf")) {
                        Path dest = target.resolve(source.relativize(file));
                        Files.createDirectories(dest.getParent());
                        Files.move(file, dest, StandardCopyOption.REPLACE_EXISTING);
                        count[0]++;
                    }
                    return FileVisitResult.CONTINUE;
                }
            });
            if (count[0] > 0) {
                logger.info("PDFs gerados ({}) salvos em: {}", count[0], target.toAbsolutePath());
            }
        } catch (IOException e) {
            logger.error("Erro ao mover PDFs: {}", e.getMessage());
        }
    }
}
