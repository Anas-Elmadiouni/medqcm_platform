package com.medqcm.backend.service;

import io.minio.BucketExistsArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.errors.MinioException;
import java.io.IOException;
import java.security.GeneralSecurityException;
import java.util.UUID;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class StorageService {

	private final MinioClient minioClient;
	private final String minioUrl;
	private final String bucketName;

	public StorageService(
			MinioClient minioClient,
			@Value("${minio.url}") String minioUrl,
			@Value("${minio.bucket-name}") String bucketName) {
		this.minioClient = minioClient;
		this.minioUrl = minioUrl;
		this.bucketName = bucketName;
	}

	public String uploadPdf(MultipartFile file)
			throws IOException, GeneralSecurityException, MinioException {
		boolean bucketExists = minioClient.bucketExists(
				BucketExistsArgs.builder().bucket(bucketName).build());
		if (!bucketExists) {
			minioClient.makeBucket(MakeBucketArgs.builder().bucket(bucketName).build());
		}

		String fileName = UUID.randomUUID() + ".pdf";
		minioClient.putObject(
				PutObjectArgs.builder()
						.bucket(bucketName)
						.object(fileName)
						.stream(file.getInputStream(), file.getSize(), -1)
						.contentType("application/pdf")
						.build());

		return minioUrl + "/" + bucketName + "/" + fileName;
	}

	public String extractTextFromPdf(MultipartFile file) throws IOException {
		try (PDDocument document = Loader.loadPDF(file.getBytes())) {
			return new PDFTextStripper().getText(document);
		}
	}
}
