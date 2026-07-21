package com.cinemabooking.service;

import com.cinemabooking.model.Banner;
import com.cinemabooking.model.News;
import com.cinemabooking.model.Promotion;
import com.cinemabooking.dto.NewsForm;
import com.cinemabooking.dto.PromotionForm;
import com.cinemabooking.repository.BannerRepository;
import com.cinemabooking.repository.NewsRepository;
import com.cinemabooking.repository.PromotionRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.text.Normalizer;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

@Service
public class ContentService {

    private final BannerRepository bannerRepository;
    private final PromotionRepository promotionRepository;
    private final NewsRepository newsRepository;

    public ContentService(
        BannerRepository bannerRepository,
        PromotionRepository promotionRepository,
        NewsRepository newsRepository
    ) {
        this.bannerRepository = bannerRepository;
        this.promotionRepository = promotionRepository;
        this.newsRepository = newsRepository;
    }

    public List<Banner> activeBanners() {
        return bannerRepository.findByStatusOrderByDisplayOrderAsc("active");
    }

    public List<Banner> allBanners() {
        return bannerRepository.findAll();
    }

    @Transactional
    public void deleteBanner(Long id) {
        Banner banner = bannerRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy banner"));
        bannerRepository.delete(banner);
    }

    public List<Promotion> activePromotions() {
        return promotionRepository.findByStatusOrderByValidFromDesc("active");
    }

    public List<News> publishedNews() {
        return newsRepository.findByStatusOrderByPublishDateDesc("published");
    }

    public News getNews(Long id) {
        return newsRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy tin tức"));
    }

    @Transactional
    public News getPublishedNews(String slug) {
        News news = newsRepository.findBySlug(slug)
            .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy tin tức"));
        if (!"published".equals(news.getStatus())) {
            throw new EntityNotFoundException("Không tìm thấy tin tức");
        }
        news.setViews((news.getViews() == null ? 0 : news.getViews()) + 1);
        return news;
    }

    @Transactional
    public News saveNews(NewsForm form, String imageUrl) {
        boolean isNew = form.getId() == null;
        News news = isNew ? new News() : getNews(form.getId());
        news.setTitle(form.getTitle());
        news.setSlug(normalizeSlug(form.getSlug() == null || form.getSlug().isBlank() ? form.getTitle() : form.getSlug()));
        news.setSummary(form.getSummary());
        news.setContent(form.getContent());
        news.setAuthor(form.getAuthor());
        news.setCategory(form.getCategory());
        news.setImageUrl(imageUrl != null ? imageUrl : form.getImageUrl());
        if (isNew || news.getPublishDate() == null) {
            news.setPublishDate(LocalDateTime.now());
        }
        news.setStatus(form.getStatus());
        if (news.getViews() == null) {
            news.setViews(0);
        }
        return newsRepository.save(news);
    }

    @Transactional
    public void deleteNews(Long id) {
        newsRepository.delete(getNews(id));
    }

    public NewsForm toNewsForm(News news) {
        NewsForm form = new NewsForm();
        form.setId(news.getId());
        form.setTitle(news.getTitle());
        form.setSlug(news.getSlug());
        form.setSummary(news.getSummary());
        form.setContent(news.getContent());
        form.setAuthor(news.getAuthor());
        form.setCategory(news.getCategory());
        form.setImageUrl(news.getImageUrl());
        form.setStatus(news.getStatus());
        return form;
    }

    public Promotion getPromotion(Long id) {
        return promotionRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy khuyến mãi"));
    }

    @Transactional
    public Promotion savePromotion(PromotionForm form, String imageUrl) {
        Promotion promotion = form.getId() == null ? new Promotion() : getPromotion(form.getId());
        promotion.setTitle(form.getTitle());
        promotion.setDescription(form.getDescription());
        promotion.setDiscount(form.getDiscount());
        promotion.setDiscountType(form.getDiscountType());
        promotion.setValidFrom(form.getValidFrom());
        promotion.setValidTo(form.getValidTo());
        promotion.setImageUrl(imageUrl != null ? imageUrl : form.getImageUrl());
        promotion.setTerms(form.getTerms());
        promotion.setStatus(form.getStatus());
        return promotionRepository.save(promotion);
    }

    @Transactional
    public void deletePromotion(Long id) {
        promotionRepository.delete(getPromotion(id));
    }

    public PromotionForm toPromotionForm(Promotion promotion) {
        PromotionForm form = new PromotionForm();
        form.setId(promotion.getId());
        form.setTitle(promotion.getTitle());
        form.setDescription(promotion.getDescription());
        form.setDiscount(promotion.getDiscount());
        form.setDiscountType(promotion.getDiscountType());
        form.setValidFrom(promotion.getValidFrom());
        form.setValidTo(promotion.getValidTo());
        form.setImageUrl(promotion.getImageUrl());
        form.setTerms(promotion.getTerms());
        form.setStatus(promotion.getStatus());
        return form;
    }

    private String normalizeSlug(String input) {
        String normalized = Normalizer.normalize(input == null ? "" : input, Normalizer.Form.NFD)
            .replaceAll("\\p{M}", "")
            .toLowerCase(Locale.ROOT)
            .replaceAll("[^a-z0-9]+", "-")
            .replaceAll("(^-|-$)", "");
        return normalized.isBlank() ? "content-" + System.currentTimeMillis() : normalized;
    }
}
