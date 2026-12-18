package doctors.repository;
import java.io.*;import java.nio.file.*;import java.util.*;
public class DepartmentRepository {
 private final Path file=hospital.DataFiles.file("departments.txt");
 public DepartmentRepository(){try{Files.createDirectories(file.getParent());if(!Files.exists(file)){Files.write(file,List.of("Cardiology","Pediatrics","Dermatology","Neurology","Orthopedics","General Medicine","Dentistry"));}}catch(IOException e){throw new IllegalStateException("Cannot create departments file",e);}}
 public List<String> getAll(){try{return new ArrayList<>(Files.readAllLines(file));}catch(IOException e){throw new IllegalStateException("Cannot read departments",e);}}
 public void add(String name){if(name==null||name.isBlank())throw new IllegalArgumentException("Department name is required.");for(String d:getAll())if(d.equalsIgnoreCase(name.trim()))throw new IllegalArgumentException("Department already exists.");try(BufferedWriter w=Files.newBufferedWriter(file,StandardOpenOption.APPEND)){w.write(name.trim().replace("|","/"));w.newLine();}catch(IOException e){throw new IllegalStateException("Cannot save department",e);}}
}
