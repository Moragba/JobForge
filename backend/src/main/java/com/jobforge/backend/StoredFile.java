package com.jobforge.backend;

public record StoredFile(String fileName, byte[] fileContent,  long fileSize) {

}
