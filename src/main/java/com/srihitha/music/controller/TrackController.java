package com.srihitha.music.controller;

import com.srihitha.music.model.Track;
import com.srihitha.music.repository.TrackRepository;
import com.srihitha.music.service.FileStorageService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.*;
import java.util.List;

@RestController
@RequestMapping("/api/tracks")
public class TrackController {

    private final TrackRepository trackRepository;
    private final FileStorageService fileStorageService;

    public TrackController(TrackRepository trackRepository, FileStorageService fileStorageService) {
        this.trackRepository = trackRepository;
        this.fileStorageService = fileStorageService;
    }

    @GetMapping
    public List<Track> listAll() {
        return trackRepository.findAll();
    }

    // GET /api/tracks/{id}
    @GetMapping("/{id}")
    public Track getTrack(@PathVariable("id") Long id) {
        return trackRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Track not found"));
    }

    // POST /api/tracks/upload
    @PostMapping("/upload")
    @ResponseStatus(HttpStatus.CREATED)
    public Track uploadTrack(@RequestParam("file") MultipartFile file,
                             @RequestParam(value = "title", required = false) String title,
                             @RequestParam(value = "artistName", required = false) String artistName) throws IOException {
        String path = fileStorageService.storeFile(file);
        Track t = new Track();
        t.setTitle(title == null ? file.getOriginalFilename() : title);
        t.setArtistName(artistName == null ? "Unknown" : artistName);
        t.setAudioPath(path);
        return trackRepository.save(t);
    }

    // GET /api/tracks/{id}/stream
    @GetMapping("/{id}/stream")
    public void streamTrack(@PathVariable("id") Long id,
                            HttpServletRequest request,
                            HttpServletResponse response) throws IOException {
        Track track = trackRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Track not found"));
        File file = fileStorageService.getFile(track.getAudioPath());
        if (!file.exists()) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        long fileLength = file.length();
        String rangeHeader = request.getHeader("Range");
        long start = 0;
        long end = fileLength - 1;

        if (rangeHeader != null && rangeHeader.startsWith("bytes=")) {
            String[] ranges = rangeHeader.substring(6).split("-");
            try {
                start = Long.parseLong(ranges[0]);
                if (ranges.length > 1 && !ranges[1].isEmpty()) {
                    end = Long.parseLong(ranges[1]);
                }
            } catch (NumberFormatException e) {
                start = 0;
            }
            if (end > fileLength - 1) end = fileLength - 1;
            if (start > end) start = 0;
        }

        long contentLength = end - start + 1;

        response.reset();
        response.setBufferSize(8192);
        response.setHeader("Accept-Ranges", "bytes");
        response.setHeader("Content-Type", "audio/mpeg");
        response.setHeader("Content-Length", String.valueOf(contentLength));

        if (rangeHeader != null) {
            response.setStatus(HttpServletResponse.SC_PARTIAL_CONTENT);
            response.setHeader("Content-Range", "bytes " + start + "-" + end + "/" + fileLength);
        } else {
            response.setStatus(HttpServletResponse.SC_OK);
        }

        try (RandomAccessFile raf = new RandomAccessFile(file, "r");
             OutputStream out = response.getOutputStream()) {
            raf.seek(start);
            byte[] buffer = new byte[8192];
            long bytesLeft = contentLength;
            while (bytesLeft > 0) {
                int read = raf.read(buffer, 0, (int) Math.min(buffer.length, bytesLeft));
                if (read == -1) break;
                out.write(buffer, 0, read);
                bytesLeft -= read;
            }
            out.flush();
        }
    }

}
