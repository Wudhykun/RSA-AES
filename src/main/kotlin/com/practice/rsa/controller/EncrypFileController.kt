package com.practice.rsa.controller

import com.practice.rsa.dto.request.encryptanddecrypt.EncryptFileRequest
import com.practice.rsa.dto.response.encryptanddecrypt.EncryptFileResponse
import com.practice.rsa.service.EncryptFileService
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.multipart.MultipartFile
import java.nio.file.Files
import java.nio.file.Path

@RestController
@RequestMapping(value = ["/rsa"])
class EncrypFileController(val encryptFileService: EncryptFileService) {
    @PostMapping("/encrypt-file", consumes = [MediaType.MULTIPART_FORM_DATA_VALUE])
    fun encryptFile(
        @RequestParam("uploadFile") uploadFile: MultipartFile,
        @RequestParam("username") username: String
    ): EncryptFileResponse {
        val result = encryptFileService.encryptFile(EncryptFileRequest(uploadFile, username))

        val fileName = Path.of(result.encryptedFilePath).fileName.toString()
        val downloadUrl = "/rsa/files/$fileName"

        return EncryptFileResponse(
            encryptedFilePath = downloadUrl,
            encryptedKey = result.encryptedKey,
            initializerVector = result.initializerVector,
            originalFileName = result.originalFileName
        )
    }

    @GetMapping("/files/{fileName}", produces = [MediaType.APPLICATION_OCTET_STREAM_VALUE])
    fun downloadEncryptedFile(@PathVariable fileName: String): ResponseEntity<ByteArray> {
        val baseDir = Path.of("uploads").toAbsolutePath().normalize()
        val filePath = baseDir.resolve(fileName).normalize()
        require(filePath.startsWith(baseDir)) {"Invalid file path"}

        val bytes = Files.readAllBytes(filePath)

        return ResponseEntity.ok()
            .contentType(MediaType.APPLICATION_OCTET_STREAM)
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"$fileName\"")
            .contentLength(bytes.size.toLong())
            .body(bytes)
    }
}