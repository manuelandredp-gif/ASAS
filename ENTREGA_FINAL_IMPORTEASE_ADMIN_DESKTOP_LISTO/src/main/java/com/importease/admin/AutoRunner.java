package com.importease.admin;

import javafx.application.Platform;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.awt.Rectangle;
import java.awt.Robot;
import java.awt.Toolkit;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;

public final class AutoRunner {

    public static void main(String[] args) {
        System.out.println("🚀 Iniciando AutoRunner...");
        System.setProperty("importease.autorunner", "true");
        
        Thread appThread = new Thread(() -> {
            App.main(args);
        });
        appThread.start();

        new Thread(() -> {
            try {
                // Esperar a que la ventana principal se abra y muestre
                Thread.sleep(4000);
                System.out.println("🔍 Buscando ventana principal...");

                Stage stage = null;
                while (stage == null) {
                    List<Window> windows = Window.getWindows();
                    for (Window w : windows) {
                        if (w instanceof Stage) {
                            stage = (Stage) w;
                            break;
                        }
                    }
                    if (stage == null) {
                        Thread.sleep(500);
                    }
                }
                
                System.out.println("✅ Ventana principal encontrada: " + stage.getTitle());
                final Stage mainStage = stage;

                // 1. PANTALLA DE LOGIN Y CAPTURA
                Thread.sleep(1500); // Esperar a que renderice el login
                BufferedImage loginImage = captureStage(mainStage);
                File verifyDir = new File("screenshots");
                if (!verifyDir.exists()) verifyDir.mkdirs();
                if (loginImage != null) {
                    ImageIO.write(loginImage, "png", new File(verifyDir, "01_login_visualbounds.png"));
                    System.out.println("📸 Captura de Login guardada: screenshots/01_login_visualbounds.png");
                } else {
                    System.err.println("❌ Error al capturar Login.");
                }

                // Enviar credenciales
                Platform.runLater(() -> {
                    try {
                        Scene scene = mainStage.getScene();
                        Parent root = scene.getRoot();
                        
                        TextField emailField = findTextFieldByPrompt(root, "ejemplo@");
                        PasswordField passField = findPasswordFieldByPrompt(root, "contraseña");
                        TextField captchaField = findTextFieldByPrompt(root, "seguridad");
                        Button loginBtn = findButtonByText(root, "Ingresar");

                        if (emailField != null && passField != null && captchaField != null && loginBtn != null) {
                            emailField.setText("admin@importease.com");
                            passField.setText("Admin123456*");
                            captchaField.setText("BYPASS");
                            System.out.println("✍ Datos de login ingresados programáticamente.");
                            loginBtn.fire();
                            System.out.println("💥 Botón Ingresar accionado.");
                        } else {
                            System.err.println("❌ No se encontraron los campos de login.");
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                });

                // Esperar a que se cargue el Dashboard / MainShell
                Thread.sleep(4000);
                System.out.println("🔍 Buscando controles del Dashboard / MainShell...");

                // Recorrer los módulos de la barra lateral y tomar capturas de pantalla
                String[] modules = {
                    "Dashboard", "Usuarios", "Roles y Permisos", "Importaciones", "Documentos",
                    "Restricciones", "Entidades", "Fuentes", "Catálogos", "Contenido Web",
                    "Auditoría", "Reportes", "Configuración"
                };

                String[] filenames = {
                    "02_dashboard_sin_corte.png", "03_usuarios_sin_corte.png", "04_roles_permisos_sin_corte.png", "05_importaciones_sin_corte.png", "06_documentos_sin_corte.png",
                    "07_restricciones_sin_corte.png", "08_entidades_sin_corte.png", "09_fuentes_sin_corte.png", "10_catalogos_sin_corte.png", "11_contenido_web_sin_corte.png",
                    "12_auditoria_sin_corte.png", "13_reportes_sin_corte.png", "14_configuracion_sin_corte.png"
                };

                for (int i = 0; i < modules.length; i++) {
                    String modName = modules[i];
                    String filename = filenames[i];
                    System.out.println("👉 Cambiando al módulo: " + modName);
                    
                    final boolean[] clicked = {false};
                    Platform.runLater(() -> {
                        try {
                            Scene scene = mainStage.getScene();
                            Parent root = scene.getRoot();
                            Button modBtn = findButtonByText(root, modName);
                            if (modBtn != null) {
                                modBtn.fire();
                                clicked[0] = true;
                                System.out.println("✅ Módulo " + modName + " accionado.");
                            } else {
                                System.err.println("❌ No se encontró botón para: " + modName);
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    });

                    // Esperar renderizado
                    Thread.sleep(2500);

                    if (clicked[0]) {
                        // Tomar captura
                        BufferedImage image = captureStage(mainStage);
                        if (image != null) {
                            File destFile = new File(verifyDir, filename);
                            ImageIO.write(image, "png", destFile);
                            System.out.println("📸 Captura de módulo guardada: " + destFile.getPath());

                            // Guardar en la carpeta de artifacts de Gemini si la propiedad está definida
                            String artifactsDir = System.getProperty("artifacts.dir");
                            if (artifactsDir == null || artifactsDir.isBlank()) {
                                artifactsDir = System.getenv("GEMINI_ARTIFACTS_DIR");
                            }
                            if (artifactsDir != null && !artifactsDir.isBlank()) {
                                File artDir = new File(artifactsDir);
                                if (artDir.exists()) {
                                    ImageIO.write(image, "png", new File(artDir, "walkthrough_" + filename.substring(3)));
                                }
                            }
                        } else {
                            System.err.println("❌ Error al capturar módulo " + modName);
                        }
                    }
                }

                System.out.println("🎉 Walkthrough completado con éxito! Saliendo de AutoRunner...");
                Platform.runLater(mainStage::close);
                System.exit(0);

            } catch (Exception e) {
                e.printStackTrace();
                System.exit(1);
            }
        }).start();
    }

    private static TextField findTextFieldByPrompt(Parent parent, String promptPart) {
        for (Node node : parent.getChildrenUnmodifiable()) {
            if (node instanceof TextField && !(node instanceof PasswordField)) {
                TextField tf = (TextField) node;
                if (tf.getPromptText() != null && tf.getPromptText().contains(promptPart)) {
                    return tf;
                }
            }
            if (node instanceof Parent) {
                TextField tf = findTextFieldByPrompt((Parent) node, promptPart);
                if (tf != null) return tf;
            }
        }
        return null;
    }

    private static PasswordField findPasswordFieldByPrompt(Parent parent, String promptPart) {
        for (Node node : parent.getChildrenUnmodifiable()) {
            if (node instanceof PasswordField) {
                PasswordField pf = (PasswordField) node;
                if (pf.getPromptText() != null && pf.getPromptText().contains(promptPart)) {
                    return pf;
                }
            }
            if (node instanceof Parent) {
                PasswordField pf = findPasswordFieldByPrompt((Parent) node, promptPart);
                if (pf != null) return pf;
            }
        }
        return null;
    }

    private static Button findButtonByText(Parent parent, String text) {
        for (Node node : parent.getChildrenUnmodifiable()) {
            if (node instanceof Button) {
                Button b = (Button) node;
                if (b.getText() != null && b.getText().contains(text)) {
                    return b;
                }
                if (b.getGraphic() != null && searchGraphicForText(b.getGraphic(), text)) {
                    return b;
                }
            }
            if (node instanceof Parent) {
                Button b = findButtonByText((Parent) node, text);
                if (b != null) return b;
            }
        }
        return null;
    }

    private static boolean searchGraphicForText(Node node, String text) {
        if (node instanceof Label) {
            Label l = (Label) node;
            if (l.getText() != null && l.getText().contains(text)) {
                return true;
            }
        }
        if (node instanceof Parent) {
            for (Node child : ((Parent) node).getChildrenUnmodifiable()) {
                if (searchGraphicForText(child, text)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static void printNodes(Node node, String indent) {
        if (node == null) return;
        String type = node.getClass().getSimpleName();
        String extra = "";
        if (node instanceof Label) {
            extra = "text='" + ((Label) node).getText() + "'";
        } else if (node instanceof Button) {
            extra = "text='" + ((Button) node).getText() + "', graphic=" + (((Button) node).getGraphic() != null ? ((Button) node).getGraphic().getClass().getSimpleName() : "null");
        } else if (node instanceof TextField) {
            extra = "prompt='" + ((TextField) node).getPromptText() + "', text='" + ((TextField) node).getText() + "'";
        }
        System.out.println(indent + type + " " + extra);
        if (node instanceof Parent) {
            for (Node child : ((Parent) node).getChildrenUnmodifiable()) {
                printNodes(child, indent + "  ");
            }
        }
    }

    private static BufferedImage captureStage(Stage stage) {
        try {
            java.util.concurrent.CountDownLatch latch = new java.util.concurrent.CountDownLatch(1);
            final javafx.scene.image.WritableImage[] snapshotHolder = new javafx.scene.image.WritableImage[1];
            Platform.runLater(() -> {
                try {
                    Scene scene = stage.getScene();
                    javafx.scene.image.WritableImage img = scene.snapshot(null);
                    snapshotHolder[0] = img;
                } catch (Exception e) {
                    e.printStackTrace();
                } finally {
                    latch.countDown();
                }
            });
            latch.await();
            javafx.scene.image.WritableImage img = snapshotHolder[0];
            if (img == null) return null;
            
            int w = (int) img.getWidth();
            int h = (int) img.getHeight();
            BufferedImage bimg = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
            javafx.scene.image.PixelReader pr = img.getPixelReader();
            for (int y = 0; y < h; y++) {
                for (int x = 0; x < w; x++) {
                    bimg.setRGB(x, y, pr.getArgb(x, y));
                }
            }
            return bimg;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
