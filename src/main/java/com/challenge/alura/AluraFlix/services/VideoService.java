package com.challenge.alura.AluraFlix.services;

import com.challenge.alura.AluraFlix.dtos.videos.VideoRequest;
import com.challenge.alura.AluraFlix.entities.videos.Video;
import com.challenge.alura.AluraFlix.dtos.videos.VideoResponse;
import com.challenge.alura.AluraFlix.exception.BadRequestException;
import com.challenge.alura.AluraFlix.exception.NotFoundException;
import com.challenge.alura.AluraFlix.repositories.CategoryRepository;
import com.challenge.alura.AluraFlix.repositories.VideoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.Locale;
import java.util.stream.Collectors;

@Service
public class VideoService {
    @Autowired
    private VideoRepository videoRepository;
    @Autowired
    private CategoryRepository categoryRepository;

    public VideoResponse saveVideo(VideoRequest videoRequest){
        searchCategory(videoRequest);
        Video video = videoRequest.toVideo();
        video.setUrl(embedUrl(video.getUrl()));
        return new VideoResponse(videoRepository.save(video));
    }

    public Page<VideoResponse> getAllVideos(Pageable pageable){
        return new PageImpl<>(videoRepository.findAll(pageable)
                .stream()
                .map(VideoResponse::new)
                .collect(Collectors.toList())
        );
    }

    public VideoResponse getByIdVideo(String id){
        return new VideoResponse(getIdOrThrow(id));
    }

    public VideoResponse updateVideo(String id, VideoRequest videoRequest) {
      return videoRepository.findById(id).map(videoUpdate -> {
          videoUpdate.setTitle(videoRequest.getTitle());
          videoUpdate.setDescription(videoRequest.getDescription());
          videoUpdate.setUrl(embedUrl(videoRequest.getUrl()));
          return new VideoResponse(videoRepository.save(videoUpdate));
      }).orElseThrow(() -> new NotFoundException("Video not found"));
    }

    public void deleteVideo(String id){
        videoRepository.deleteById(getIdOrThrow(id).getId());
    }

    public Page<VideoResponse> getByTitleVideo(String title, Pageable pageable) {
        return new PageImpl<>(videoRepository.findByTitleContains(title, pageable)
                .map(VideoResponse::new)
                .getContent()
        );
    }

    private Video getIdOrThrow(String id){
        return videoRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("video not found"));
    }

    private void searchCategory(VideoRequest videoRequest){
        videoRequest.setCategory(
                categoryRepository.findById(videoRequest.getCategory().getId())
                        .orElseThrow(() -> new BadRequestException("category doesn't exist")));
    }

    private String embedUrl(String url) {
        if (url == null) return null;
        try {
            URI uri = new URI(url);
            if (uri.getHost() == null || !("https".equalsIgnoreCase(uri.getScheme())
                    || "http".equalsIgnoreCase(uri.getScheme()))) return url;

            String path = uri.getRawPath();
            String id = switch (uri.getHost().toLowerCase(Locale.ROOT)) {
                case "youtube.com", "www.youtube.com", "m.youtube.com" ->
                        "/watch".equals(path)
                                ? UriComponentsBuilder.fromUri(uri).build().getQueryParams().getFirst("v")
                                : null;
                case "youtu.be" -> path.startsWith("/") ? path.substring(1) : null;
                default -> null;
            };
            return id != null && id.matches("[a-zA-Z0-9_-]+")
                    ? "https://www.youtube.com/embed/" + id : url;
        } catch (URISyntaxException e) {
            return url;
        }
    }
}
