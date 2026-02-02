package com.cmd.MyCmd.service;

// this service i were all my commands would be listed out pls

import com.cmd.MyCmd.entity.AppUsage;
import com.cmd.MyCmd.entity.CommandEntity;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.PdfReader;
import com.itextpdf.text.pdf.PdfWriter;
import com.itextpdf.text.pdf.parser.PdfReaderContentParser;
import com.itextpdf.text.pdf.parser.SimpleTextExtractionStrategy;
import com.itextpdf.text.pdf.parser.TextExtractionStrategy;
import org.apache.poi.hwpf.HWPFDocument;
import org.apache.poi.hwpf.extractor.WordExtractor;
import org.apache.poi.xwpf.usermodel.BreakType;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFRun;
import org.springframework.stereotype.Service;

import javax.script.ScriptEngine;
import javax.script.ScriptEngineManager;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

@Service
public class CommandRegistryService {

    private final Map<String, CommandEntity> commands = new HashMap<>();
    private final AppUsageService appUsageService;
    public CommandRegistryService() {
        loadCommands();
        appUsageService = new AppUsageService();
    }

    private File currentDir = new File(".");
    private Stack<File> previousDirs = new Stack<>();


    private void loadCommands(){
        registerCommand(new CommandEntity(
                "show_commands",
                "List all available commands",
                args -> {
                    return "Available commands: " + String.join(", ", commands.keySet());
                }
        ));

        // to get users time
        registerCommand(new CommandEntity(
                "time",
                "Get current time based on time zone",
                args -> {
                    try {
                        // Get server default timezone
                        ZoneId userZone = ZoneId.systemDefault(); // fallback to server time zone
                        ZonedDateTime userTime = ZonedDateTime.now(userZone);

                        return "Current time: " + userTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss z"));
                    } catch (Exception e) {
                        return "Could not get current time";
                    }
                }
        ));

        // to list all files in a current directory
        registerCommand(new CommandEntity(
                "print_out_files",
                "List files and folders in current directory with types and nested contents",
                args -> {
                    StringBuilder output = new StringBuilder();

                    File[] files = currentDir.listFiles();
                    if (files == null) {
                        return "Could not access current directory.";
                    }

                    listFilesRecursive(currentDir, "", output);

                    return output.toString();
                }
        ));


        // to search for a file in a directory pls
        registerCommand(new CommandEntity(
                "search",
                "Search for a file in a directory",
                args -> {
                    if (args.length == 0) return "Please provide the search keyword.";

                    String keyword = String.join(" ", args);
                    File[] files = currentDir.listFiles();

                    if (files == null) {
                        return "Could not access current directory.";
                    }

                    List<String> matchingFiles = Arrays.stream(files)
                            .filter(file -> file.getName().contains(keyword))
                            .map(File::getName)
                            .collect(Collectors.toList());

                    if (matchingFiles.isEmpty()) {
                        return "No files found matching the keyword.";
                    }

                    return "Matching files: " + String.join(", ", matchingFiles);
                }
        ));

        // to change directory pls
        registerCommand(new CommandEntity(
                "to->",
                "Change current directory",
                args -> {

                    if (args.length == 0) return "Please provide the directory path.";

                    String keyword = String.join(" ", args);

                    if (keyword.equals("..")){
                        File parent = currentDir.getParentFile();
                        if (parent != null) {
                            currentDir = parent;
                        } else {
                            System.out.println("Already at the root directory!");
                        }
                    }else {
                        File newDir = new File(currentDir, keyword);
                        if (newDir.exists() && newDir.isDirectory()) {
                            currentDir = newDir;
                        } else {
                            System.out.println("Folder not found: " + keyword);
                        }
                    }
                    return "Current directory: " + currentDir.getAbsolutePath();

                }
        ));

        // now this command is to read the content of a file so here u have to enter its actaul name
        registerCommand(new CommandEntity(
                "read",
                "Read the content of a file by entering its direct name",
                args -> {
                    // so first we search the current file and then searech for the file in the current dir if found with continue else we end it
                    if (args.length == 0) return "Please provide the file name.";

                    String keyword = String.join(" ", args);
                    File[] files = currentDir.listFiles();
                    if (files == null) {
                        return "Could not access current directory.";
                    }
                    // now we would loop through the files and search and return the first found file
                    String foundFile = Arrays.stream(files)
                            .map(File::getName)
                            .filter(name -> name.equalsIgnoreCase(keyword))
                            .findFirst()
                            .orElse(null); // null if not found
                    if (foundFile == null){
                        return "NO FILE FOUND";
                    }

                    // now we are going to read the content of that file
                    File fileContent = new File(currentDir, foundFile);
                    try {
                        return Files.readString(fileContent.toPath()); // returns file content
                    } catch (IOException e) {
                        return "Error reading file: " + e.getMessage();
                    }
                }
        ));

        // now to delete  file pls , first search then delete
        registerCommand(new CommandEntity(
                // so first we search then we delete
                "delete",
                "Delete a file by entering its direct name",
                args -> {
                    if (args.length == 0) return "Please provide the file name.";

                    String keyword = String.join(" ", args);
                    File[] files = currentDir.listFiles();
                    if (files == null) {
                        return "Could not access current directory.";
                    }
                    // now we would loop through the files and search and return the first found file
                    String foundFile = Arrays.stream(files)
                            .map(File::getName)
                            .filter(name -> name.equalsIgnoreCase(keyword))
                            .findFirst()
                            .orElse(null); // null if not found

                    if (foundFile == null){
                        return "NO FILE FOUND";
                    }

                    File deletedFile = new File(currentDir, foundFile);
                    try {
                        if (deletedFile.exists() && deletedFile.isFile()) {
                            boolean deleted = deletedFile.delete();
                            if (deleted) {
                                return "File deleted successfully";
                            } else {
                                return "Failed to delete file";
                            }
                        } else {
                            return "File not found or is a directory";
                        }
                    }catch (Exception e){
                        return "Error deleting file: " + e.getMessage();
                    }
                }
        ));

        // to duplicate a file
        registerCommand(new CommandEntity(
                "duplicate",
                "Duplicate a file by entering its direct name",
                args -> {
                    if (args.length < 1) return "Please provide the original file name first.";
                    String originalFileName = args[0];

                    File[] file = currentDir.listFiles();
                    if (file == null) {
                        return "Could not access current directory.";
                    }

                    // 1️⃣ Search for the original file
                    String foundFileName = Arrays.stream(file)
                            .map(File::getName)
                            .filter(name -> name.equalsIgnoreCase(originalFileName))
                            .findFirst()
                            .orElse(null);

                    if (foundFileName == null) return "Original file not found: " + originalFileName;
                    File originalFile = new File(currentDir, foundFileName);

                    //to ask for the new duplicate name
                    if (args.length < 2) return "Please provide the new duplicate file name as the second argument.";
                    String newFileName = args[1];
                    File duplicateFile = new File(currentDir, newFileName);

                    if (duplicateFile.exists()) return "A file with this name already exists: " + newFileName;

                    try {
                        Files.copy(originalFile.toPath(), duplicateFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
                        return "File duplicated successfully: " + newFileName;
                    } catch (IOException e) {
                        return "Error duplicating file: " + e.getMessage();
                    }
                }
        ));

        // to rename a file and here we enter our current file name then after we enter the reanmed name and check if it doesnt exit then we proceed
        registerCommand(new CommandEntity(
                "rename",
                "Rename a file by entering its direct name",
                args -> {
                    if (args.length < 1) return "Please provide the original file name first.";
                    String originalFileName = args[0];

                    File[] file = currentDir.listFiles();
                    if (file == null) {
                        return "Could not access current directory.";
                    }
                    // 1️⃣ Search for the original file
                    String foundFileName = Arrays.stream(file)
                            .map(File::getName)
                            .filter(name -> name.equalsIgnoreCase(originalFileName))
                            .findFirst()
                            .orElse(null);

                    if (foundFileName == null) return "Original file not found: " + originalFileName;

                    File originalFile = new File(currentDir, foundFileName);

                    // to enter the new file name
                    if (args.length < 2) return "Please provide the new file name as the second argument.";
                    String newFileName = args[1];
                    File newFile = new File(currentDir, newFileName);
                    if (newFile.exists()) return "A file with this name already exists: " + newFileName;

                    boolean renamed = originalFile.renameTo(newFile);

                    if (renamed) {
                        return "File renamed successfully to: " + newFileName;
                    } else {
                        return "Failed to rename file. Make sure it is not open or locked.";
                    }

                }));


        // now we would be working on conversion commands to converts files to pdf, word and ppt and convert images to pdf

        //1 to convert word to pdf , here before its done we search then check the file type if its word we proceed

        registerCommand(new CommandEntity(
                "convert_to_pdf",
                "Convert a Word document (.doc or .docx) to PDF",
                args -> {
                    if (args.length == 0) return "Please provide the Word file name.";
                    String keyword = String.join(" ", args);

                    File[] files = currentDir.listFiles();
                    if (files == null) return "Could not access current directory.";

                    // 1️⃣ Search for the file
                    String foundFileName = Arrays.stream(files)
                            .map(File::getName)
                            .filter(name -> name.equalsIgnoreCase(keyword))
                            .findFirst()
                            .orElse(null);

                    if (foundFileName == null) return "NO FILE FOUND";

                    File wordFile = new File(currentDir, foundFileName);
                    String ext = getFileExtension(wordFile).toLowerCase();

                    // 2️⃣ Prepare PDF output file
                    File pdfFile = new File(currentDir, foundFileName.replaceAll("\\.docx?$", ".pdf"));

                    try {
                        Document pdfDoc = new Document();
                        PdfWriter.getInstance(pdfDoc, new FileOutputStream(pdfFile));
                        pdfDoc.open();
                        Font font = new Font();
                        font.setSize(12);

                        // 3️⃣ Handle .docx
                        if (ext.equals("docx")) {
                            try (XWPFDocument docx = new XWPFDocument(new FileInputStream(wordFile))) {
                                docx.getParagraphs().forEach(para -> {
                                    try {
                                        pdfDoc.add(new Paragraph(para.getText(), font));
                                    } catch (DocumentException e) {
                                        e.printStackTrace();
                                    }
                                });
                            }

                            // 4️⃣ Handle .doc
                        } else if (ext.equals("doc")) {
                            try (FileInputStream fis = new FileInputStream(wordFile);
                                 HWPFDocument doc = new HWPFDocument(fis)) {
                                WordExtractor extractor = new WordExtractor(doc);
                                for (String para : extractor.getParagraphText()) {
                                    pdfDoc.add(new Paragraph(para, font));
                                }
                            }
                        } else {
                            return "This file is not a Word document (.doc or .docx).";
                        }

                        pdfDoc.close();
                        return "PDF created successfully: " + pdfFile.getName();

                    } catch (Exception e) {
                        e.printStackTrace();
                        return "Error converting file: " + e.getMessage();
                    }
                }
        ));

        registerCommand(new CommandEntity(
                "convert-to-word",
                "Convert a PDF to a Word document (.docx)",
                args -> {
                    if (args.length == 0) return "Please provide the PDF file name.";
                    String keyword = String.join(" ", args);

                    File[] files = currentDir.listFiles();
                    if (files == null) return "Could not access current directory.";

                    String foundFileName = Arrays.stream(files)
                            .map(File::getName)
                            .filter(name -> name.equalsIgnoreCase(keyword))
                            .findFirst()
                            .orElse(null);
                    if (foundFileName == null) return "NO FILE FOUND";

                    File pdfFile = new File(currentDir, foundFileName);
                    String ext = getFileExtension(pdfFile).toLowerCase();
                    if (!ext.equals("pdf")) return "This file is not a PDF.";

                    File wordFile = new File(currentDir, foundFileName.replaceAll("\\.pdf$", ".docx"));

                    PdfReader reader = null;
                    try {
                        reader = new PdfReader(pdfFile.getAbsolutePath());
                        PdfReaderContentParser parser = new PdfReaderContentParser(reader);

                        try (XWPFDocument doc = new XWPFDocument();
                             FileOutputStream out = new FileOutputStream(wordFile)) {

                            for (int i = 1; i <= reader.getNumberOfPages(); i++) {
                                TextExtractionStrategy strategy =
                                        parser.processContent(i, new SimpleTextExtractionStrategy());
                                String text = strategy.getResultantText();

                                XWPFParagraph p = doc.createParagraph();
                                XWPFRun run = p.createRun();
                                run.setText(text);
                                if (i < reader.getNumberOfPages()) {
                                    run.addBreak(BreakType.PAGE);
                                }
                            }

                            doc.write(out);
                        }

                        return "PDF converted to Word successfully: " + wordFile.getName();

                    } catch (Exception e) {
                        e.printStackTrace();
                        return "Error converting PDF to Word: " + e.getMessage();
                    } finally {
                        if (reader != null) {
                            reader.close(); // manually close PdfReader
                        }
                    }
                }
        ));


        // now image to pdf
        registerCommand(new CommandEntity(
                "image-to-pdf",
                "Convert an image to a PDF",
                args -> {
                    if (args.length == 0) return "Please provide the image file name.";
                    String keyword = String.join(" ", args);

                    File[] files = currentDir.listFiles();
                    if (files == null) return "Could not access current directory.";

                    // 1️⃣ Search for image file
                    String foundFileName = Arrays.stream(files)
                            .map(File::getName)
                            .filter(name -> name.equalsIgnoreCase(keyword))
                            .findFirst()
                            .orElse(null);
                    if (foundFileName == null) return "NO FILE FOUND";

                    File imageFile = new File(currentDir, foundFileName);
                    String ext = getFileExtension(imageFile).toLowerCase();

                    if (!ext.equals("png") && !ext.equals("jpg") && !ext.equals("jpeg"))
                        return "This file is not a supported image.";

                    File pdfFile = new File(
                            currentDir,
                            foundFileName.replaceAll("\\.(png|jpg|jpeg)$", ".pdf")
                    );

                    try (FileOutputStream fos = new FileOutputStream(pdfFile)) {

                        Document document = new Document();
                        PdfWriter.getInstance(document, fos);

                        document.open();

                        Image image = Image.getInstance(imageFile.getAbsolutePath());
                        image.scaleToFit(
                                document.getPageSize().getWidth() - 50,
                                document.getPageSize().getHeight() - 50
                        );
                        image.setAlignment(Image.ALIGN_CENTER);

                        document.add(image);
                        document.close();

                        return "Image converted to PDF successfully: " + pdfFile.getName();

                    } catch (Exception e) {
                        e.printStackTrace();
                        return "Error converting image to PDF: " + e.getMessage();
                    }
                }
        ));


        // create empty file with chosen file type
        registerCommand(new CommandEntity(
                "create_empty_file",
                "Create an empty file by choosing a file type",
                args -> {

                    if (args.length < 2) {
                        return "Usage: create empty file <name> <type>\n" +
                                "Available types: txt, docx, pdf, json, html, csv";
                    }

                    String fileName = args[0];
                    String fileType = args[1].toLowerCase();

                    // 1️⃣ Allowed file types
                    Map<String, String> allowedTypes = Map.of(
                            "txt", ".txt",
                            "docx", ".docx",
                            "pdf", ".pdf",
                            "json", ".json",
                            "html", ".html",
                            "csv", ".csv"
                    );

                    // 2️⃣ Validate file type
                    if (!allowedTypes.containsKey(fileType)) {
                        return "Invalid file type.\nAvailable types: " + allowedTypes.keySet();
                    }

                    // 3️⃣ Build full file name
                    String fullFileName = fileName + allowedTypes.get(fileType);
                    File newFile = new File(currentDir, fullFileName);

                    // 4️⃣ Prevent overwrite
                    if (newFile.exists()) {
                        return "File already exists: " + newFile.getName();
                    }

                    try {
                        newFile.createNewFile();
                        return "File created successfully: " + newFile.getName();
                    } catch (IOException e) {
                        return "Error creating file: " + e.getMessage();
                    }
                }
        ));


        // now create a dir or a folder
        registerCommand(new CommandEntity(
                "add_folder",
                "This command is to create a new folder or dir",
                args -> {
                    if (args.length == 0) return "Please provide the folder name.";
                    String keyword = String.join(" ", args);
                    File newDir = new File(currentDir, keyword);
                    if (newDir.exists()) return "Folder already exists: " + keyword;
                    if (newDir.mkdir()) return "Folder created successfully: " + keyword;
                    else return "Error creating folder: " + keyword;
                }
        ));

        // to delete a folder
        registerCommand(new CommandEntity(
                "delete_folder",
                "This command is to delete a folder or dir",
                args -> {
                    if (args.length == 0) return "Please provide the folder name.";
                    String keyword = String.join(" ", args);
                    File newDir = new File(currentDir, keyword);
                    if (!newDir.exists()) return "Folder not found: " + keyword;
                    if (newDir.delete()) return "Folder deleted successfully: " + keyword;
                    else return "Error deleting folder: " + keyword;
                }
        ));


        // ================= CLOSE BY NAME =================
        registerCommand(new CommandEntity(
                "close",
                "Closes a running application by name",
                args -> {
                    if (args.length == 0) {
                        return "Usage: close <app-name>";
                    }

                    String app = args[0].toLowerCase();

                    // Add .exe if missing
                    if (!app.endsWith(".exe")) {
                        app += ".exe";
                    }

                    try {
                        new ProcessBuilder(
                                "cmd", "/c", "taskkill", "/IM", app, "/F"
                        ).start();

                        return "Attempted to close: " + app;
                    } catch (Exception e) {
                        return "Failed to close app: " + e.getMessage();
                    }
                }
        ));


        // ================= CLOSE ALL USER APPS =================
        registerCommand(new CommandEntity(
                "closeall",
                "Closes common user applications",
                args -> {

                    String[] commonApps = {
                            "chrome.exe",
                            "msedge.exe",
                            "brave.exe",
                            "firefox.exe",
                            "notepad.exe",
                            "idea64.exe",
                            "code.exe"
                    };

                    int closed = 0;

                    for (String app : commonApps) {
                        try {
                            new ProcessBuilder(
                                    "cmd", "/c", "taskkill", "/IM", app, "/F"
                            ).start();
                            closed++;
                        } catch (Exception ignored) {}
                    }

                    return "Closed " + closed + " common applications.";
                }
        ));


        // ================= FREE RAM =================
        // ================= FREE RAM (SAFE) =================
        registerCommand(new CommandEntity(
                "freeram",
                "Shows memory usage and triggers Java GC",
                args -> {
                    try {
                        Runtime runtime = Runtime.getRuntime();

                        long before = runtime.freeMemory();

                        // Hint JVM to run garbage collection
                        System.gc();

                        long after = runtime.freeMemory();

                        return String.format(
                                "Memory info:%nFree before: %d MB%nFree after: %d MB%nNote: Windows manages RAM automatically.",
                                before / (1024 * 1024),
                                after / (1024 * 1024)
                        );

                    } catch (Exception e) {
                        return "Failed to check memory: " + e.getMessage();
                    }
                }
        ));



        // ================= CLEAN TEMP FILES =================
        // ================= CLEAN TEMP FILES =================
        registerCommand(new CommandEntity(
                "cleantemp",
                "Deletes temporary files to free disk space",
                args -> {
                    try {
                        // Resolve user temp directory safely
                        String userTemp = System.getenv("TEMP");

                        if (userTemp != null) {
                            new ProcessBuilder(
                                    "cmd", "/c",
                                    "del /q /f /s \"" + userTemp + "\\*\""
                            ).start();
                        }

                        // Windows temp (may partially fail without admin, that's OK)
                        new ProcessBuilder(
                                "cmd", "/c",
                                "del /q /f /s \"C:\\Windows\\Temp\\*\""
                        ).start();

                        return "Temporary files cleanup started.";

                    } catch (Exception e) {
                        return "Temp cleanup error: " + e.getMessage();
                    }
                } 
        ));


        // to zip a file
        registerCommand(new CommandEntity(
                "zip_file",
                "This command is to zip a file or folder",
                args -> {
                    if (args.length == 0) return "Please provide the file or folder name.";

                    String keyword = String.join(" ", args);
                    File source = new File(currentDir, keyword);

                    if (!source.exists())
                        return "File or folder not found: " + keyword;

                    File zipFile = new File(currentDir, source.getName() + ".zip");

                    try (FileOutputStream fos = new FileOutputStream(zipFile);
                         ZipOutputStream zos = new ZipOutputStream(fos)) {

                        zipSource(source, source.getName(), zos);

                        return "Zipped successfully: " + zipFile.getName();

                    } catch (IOException e) {
                        return "Error while zipping: " + e.getMessage();
                    }
                }
        ));



        registerCommand(new CommandEntity(
                "unzip_file",
                "This command is to unzip a file",
                args -> {
                    if (args.length == 0) return "Please provide the zip file name.";

                    String keyword = String.join(" ", args);
                    File zipFile = new File(currentDir, keyword);

                    if (!zipFile.exists())
                        return "Zip file not found: " + keyword;

                    String outputFolderName = zipFile.getName().replace(".zip", "");
                    File outputDir = new File(currentDir, outputFolderName);

                    try (ZipInputStream zis = new ZipInputStream(new FileInputStream(zipFile))) {

                        ZipEntry entry;
                        byte[] buffer = new byte[1024];

                        while ((entry = zis.getNextEntry()) != null) {
                            File newFile = new File(outputDir, entry.getName());

                            if (entry.isDirectory()) {
                                newFile.mkdirs();
                                continue;
                            }

                            newFile.getParentFile().mkdirs();

                            try (FileOutputStream fos = new FileOutputStream(newFile)) {
                                int len;
                                while ((len = zis.read(buffer)) > 0) {
                                    fos.write(buffer, 0, len);
                                }
                            }
                        }

                        return "Unzipped successfully to: " + outputDir.getName();

                    } catch (IOException e) {
                        return "Error while unzipping: " + e.getMessage();
                    }
                }
        ));


        // to show system information
        registerCommand(new CommandEntity(
                "system_info",
                "This command is to show system information",
                args -> {
                    StringBuilder info = new StringBuilder();

                    info.append("OS Name: ").append(System.getProperty("os.name")).append("\n");
                    info.append("OS Version: ").append(System.getProperty("os.version")).append("\n");
                    info.append("Architecture: ").append(System.getProperty("os.arch")).append("\n");
                    info.append("User: ").append(System.getProperty("user.name")).append("\n");
                    info.append("Java Version: ").append(System.getProperty("java.version")).append("\n");
                    info.append("Processors: ").append(Runtime.getRuntime().availableProcessors());

                    return info.toString();
                }));

        // to view system storage
        registerCommand(new CommandEntity(
                "system_storage",
                "This command is to show system storage",
                args -> {
                        long total = currentDir.getTotalSpace();
                        long freeSpace = currentDir.getFreeSpace();
                        long usedSpace = total - freeSpace;

                    return "Total: " + (total / 1_000_000_000) + " GB\n" +
                            "Used: " + (usedSpace / 1_000_000_000) + " GB\n" +
                            "Free: " + (freeSpace / 1_000_000_000) + " GB";
                }));

        // to show currently running apps
        registerCommand(new CommandEntity(
                "running_apps",
                "This command is to show currently runnings apps and software",
                args -> {
                    StringBuilder result = new StringBuilder();

                    ProcessHandle.allProcesses()
                            .filter(ProcessHandle::isAlive)
                            .forEach(ph ->{
                                ph.info().command().ifPresent(cmd ->
                                        result.append(cmd).append("\n"));
                            });

                    return result.length() == 0 ? "No running apps found." : result.toString();
                }
        ));


        // to open softwares
        // Register the 'open' command
        registerCommand(new CommandEntity(
                "open->",
                "Opens an application",
                args -> {
                    if (args.length == 0) {
                        return "Provide application name.";
                    }

                    String appName = String.join(" ", args);
                    return ApplicationOpener.openApplication(appName);
                }
        ));


        // Open Chrome
        registerCommand(new CommandEntity(
                "open_chrome",
                "Opens Google Chrome",
                args -> {
                    try {
                        Runtime.getRuntime().exec("C:\\Program Files\\Google\\Chrome\\Application\\chrome.exe");
                        return "Opening Google Chrome...";
                    } catch (Exception e) {
                        return "Failed to open Google Chrome: " + e.getMessage();
                    }
                }
        ));

// Open IntelliJ IDEA
        registerCommand(new CommandEntity(
                "open_intellij",
                "Opens IntelliJ IDEA",
                args -> {
                    try {
                        Runtime.getRuntime().exec("C:\\Program Files\\JetBrains\\IntelliJ IDEA\\bin\\idea64.exe");
                        return "Opening IntelliJ IDEA...";
                    } catch (Exception e) {
                        return "Failed to open IntelliJ IDEA: " + e.getMessage();
                    }
                }
        ));

// Open Brave Browser
        registerCommand(new CommandEntity(
                "open_brave",
                "Opens Brave Browser",
                args -> {
                    try {
                        Runtime.getRuntime().exec("C:\\Program Files\\Brave\\Application\\brave.exe");
                        return "Opening Brave Browser...";
                    } catch (Exception e) {
                        return "Failed to open Brave Browser: " + e.getMessage();
                    }
                }
        ));

// Open Microsoft Edge
        registerCommand(new CommandEntity(
                "open_edge",
                "Opens Microsoft Edge",
                args -> {
                    try {
                        Runtime.getRuntime().exec("C:\\Program Files (x86)\\Microsoft\\Edge\\Application\\msedge.exe");
                        return "Opening Microsoft Edge...";
                    } catch (Exception e) {
                        return "Failed to open Microsoft Edge: " + e.getMessage();
                    }
                }
        ));


        // availiable networks and uptime
        registerCommand(new CommandEntity(
                "network_info",
                "Shows network information",
                args -> {
                    try {
                        Enumeration<NetworkInterface> nets =
                                NetworkInterface.getNetworkInterfaces();

                        StringBuilder sb = new StringBuilder();

                        while (nets.hasMoreElements()) {
                            NetworkInterface net = nets.nextElement();
                            sb.append(net.getName())
                                    .append(" - ")
                                    .append(net.isUp() ? "UP" : "DOWN")
                                    .append("\n");
                        }

                        return sb.toString();

                    } catch (Exception e) {
                        return "Network error: " + e.getMessage();
                    }
                }
        ));


        // to shutdown the system
        registerCommand(new CommandEntity(
                "shutdown",
                "Shuts down the system",
                args -> {
                    try {
                        Runtime.getRuntime().exec("shutdown -s -t 0"); // Windows
                        return "System shutting down...";
                    } catch (Exception e) {
                        return "Shutdown failed: " + e.getMessage();
                    }
                }
        ));


        // to restart the system
        registerCommand(new CommandEntity(
                "restart",
                "Restarts the system",
                args -> {
                    try {
                        Runtime.getRuntime().exec("shutdown -r -t 0"); // Windows
                        return "System restarting...";
                    } catch (Exception e) {
                        return "Restart failed: " + e.getMessage();
                    }
                }
        ));


        registerCommand(new CommandEntity(
                "calc",
                "Solves a mathematical expression",
                args -> {
                    if (args.length == 0) return "Enter a math expression.";

                    String expression = String.join(" ", args);

                    try {
                        ScriptEngine engine =
                                new ScriptEngineManager().getEngineByName("JavaScript");

                        Object result = engine.eval(expression);
                        return "Result: " + result;

                    } catch (Exception e) {
                        return "Invalid expression.";
                    }
                }
        ));


        registerCommand(new CommandEntity(
                "ip_info",
                "Shows IP information",
                args -> {
                    try {
                        InetAddress local = InetAddress.getLocalHost();

                        return "Host Name: " + local.getHostName() + "\n" +
                                "IP Address: " + local.getHostAddress();

                    } catch (Exception e) {
                        return "IP error: " + e.getMessage();
                    }
                }
        ));


        // to show app usage in the last 24hrs pls
        registerCommand(new CommandEntity(
                "app_usage",
                "this command is to show apps which have been used in the last 24 hours and their time usage",
                args -> {

                    LocalDateTime last24Hours = LocalDateTime.now().minusHours(24);

                    // Get usage records from the last 24 hours
                    List<AppUsage> usages =
                            appUsageService.getUsageSince(last24Hours);

                    if (usages.isEmpty()) {
                        return "No app usage recorded in the last 24 hours.";
                    }

                    // Group by app name and sum usage time
                    Map<String, Long> usageSummary = new HashMap<>();

                    for (AppUsage usage : usages) {
                        usageSummary.merge(
                                usage.getAppName(),
                                usage.getDurationMinutes(),
                                Long::sum
                        );
                    }

                    // Build output string
                    StringBuilder output = new StringBuilder();
                    output.append("App usage in the last 24 hours:\n");

                    usageSummary.forEach((app, minutes) ->
                            output.append(app)
                                    .append(" → ")
                                    .append(minutes)
                                    .append(" minutes\n")
                    );

                    return output.toString();
                }
        ));


        registerCommand(new CommandEntity(
                "moveTo->",
                "Navigate to any directory (absolute or relative). Use '..' for parent, '-' for previous.",
                args -> {
                    if (args.length == 0) return "Please provide the directory path.";

                    String path = String.join(" ", args);
                    File newDir;

                    if (path.equals("..")) {
                        File parent = currentDir.getParentFile();
                        if (parent != null) {
                            previousDirs.push(currentDir); // save current directory
                            currentDir = parent;
                        } else {
                            return "Already at the root directory!";
                        }
                    } else if (path.equals("-")) {
                        if (!previousDirs.isEmpty()) {
                            currentDir = previousDirs.pop();
                        } else {
                            return "No previous directory in history.";
                        }
                    } else {
                        newDir = new File(path); // absolute path
                        if (!newDir.isAbsolute()) {
                            newDir = new File(currentDir, path); // relative path
                        }

                        if (newDir.exists() && newDir.isDirectory()) {
                            previousDirs.push(currentDir); // save current directory
                            currentDir = newDir;
                        } else {
                            return "Directory not found: " + path;
                        }
                    }

                    return "Current directory: " + currentDir.getAbsolutePath();
                }
        ));


    }


    // Helper method to recursively list files
    void listFilesRecursive(File dir, String indent, StringBuilder sb) {
        for (File f : dir.listFiles()) {
            String type = f.isDirectory() ? "Folder" : getFileExtension(f).toUpperCase() + " File";
            sb.append(indent).append("- ").append(f.getName()).append(" [").append(type).append("]\n");

            // If directory, recurse
            if (f.isDirectory()) {
                listFilesRecursive(f, indent + "    ", sb);
            }
        }
    }


    public static String getFileExtension(File file) {
        String name = file.getName();
        int lastDot = name.lastIndexOf('.');
        if (lastDot == -1) return ""; // No extension found
        return name.substring(lastDot + 1); // Return extension without the dot
    }

    private static void zipSource(File file, String entryName, ZipOutputStream zos) throws IOException {

        if (file.isDirectory()) {
            for (File child : file.listFiles()) {
                zipSource(child, entryName + "/" + child.getName(), zos);
            }
        } else {
            try (FileInputStream fis = new FileInputStream(file)) {
                ZipEntry entry = new ZipEntry(entryName);
                zos.putNextEntry(entry);

                byte[] buffer = new byte[1024];
                int len;
                while ((len = fis.read(buffer)) > 0) {
                    zos.write(buffer, 0, len);
                }
            }
        }
    }



    public void registerCommand(CommandEntity command) {
        commands.put(command.getCommandName().toLowerCase(), command);
    }

    public Optional<CommandEntity> getCommand(String name) {
        return Optional.ofNullable(commands.get(name.toLowerCase()));
    }

    public List<CommandEntity> getAllCommands() {
        return new ArrayList<>(commands.values());
    }

    public String getCurrentDirectory() {
        return currentDir.getAbsolutePath();
    }

}
