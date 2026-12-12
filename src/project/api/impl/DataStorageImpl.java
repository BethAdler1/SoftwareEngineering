package project.api.impl;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import project.api.InMemoryInputSource;
import project.api.FormattedOutput;
import project.api.DataStorageAPI;
import project.api.DataStream;
import project.api.FileInputSource;
import project.api.FileOutputDestination;
import project.api.InputSource;
import project.api.OutputDestination;
import project.api.WriteResult;
//ProcessAPI implementation
public class DataStorageImpl implements DataStorageAPI {
    
    @Override
    public DataStream readInputData(InputSource source) {
      if (source == null) {
            return createFailedDataStream("Input source is null.");
        }
    // Handle typed-in numbers
        if (source instanceof InMemoryInputSource) {
            List<Integer> numbers =
                ((InMemoryInputSource) source).getNumbers();

            return new DataStream() {
                @Override
                public List<Integer> getData() {
                    return numbers;
                }
            };
        }

        //handle file input
        if (!(source instanceof FileInputSource)) {
            return createFailedDataStream("Invalid input source.");
        }
            try{

            Path path = ((FileInputSource) source).getFilePath(); //potential IOexception checked, source or path access could have NullPointerException runtime
                // Read all lines from the file
                List<String> lines = Files.readAllLines(path); //potential IOexception checked
                List<Integer> numbers = new ArrayList<>();

                for (String line : lines) {
                    // Split by whitespace or commas to handle multiple numbers per line
                    String[] tokens = line.split("[,\\s]+");
                    for (String token : tokens) {
                        if (!token.isBlank()) {
                            numbers.add(Integer.parseInt(token.trim()));//potential numberFormatException runtime
                        }
                    }
                }

                // Return an anonymous DataStream wrapping the read integers
                final List<Integer> resultNumbers = Collections.unmodifiableList(numbers);
                return new DataStream() {
                    @Override
                    public List<Integer> getData() {
                        return resultNumbers;
                    }
                };
            } catch (IOException e){
                return createFailedDataStream("Unable to read input file: " + e.getMessage());
            } catch (RuntimeException e) {
                return createFailedDataStream("Error processing input data: " + e.getMessage());
                // Log or handle reading error gracefully
          
            }
        }

        // Fallback for empty or unrecognized input sources
        private DataStream createFailedDataStream(String errorMessage) {
        return new DataStream() {
            @Override
            public List<Integer> getData() {
                return Collections.emptyList();
            }
            @Override
            public boolean isSuccessful() {
                return false;
            }
            @Override
            public String getErrorMessage() {
                return errorMessage;
            }
        };
    }
    @Override
    public WriteResult writeOutputData(OutputDestination destination, FormattedOutput data) {
    boolean success = false;

        if (destination instanceof FileOutputDestination && data != null) {
       
       
            Path path = ((FileOutputDestination) destination).getFilePath();
          

            try {
                // Ensure parent directories exist and write lines to file
                if (path.getParent() != null) {
                    Files.createDirectories(path.getParent()); //potential IOexception checked
                }
                Files.writeString(path, data.getContent()); //potential IOexception checked
                success = true;
            } catch (IOException e) {
               success = false;
            } catch (RuntimeException e) {
                success = false;
            }
        
        }
        final boolean finalSuccess = success;
        // Return a WriteResult implementation indicating the status
        return new WriteResult() {
            @Override
            public boolean isWriteSuccessful() {
                return finalSuccess;
            }
        };
    }
    }
