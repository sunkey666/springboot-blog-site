package com.example.blog.config;

import com.example.blog.model.Post;
import com.example.blog.repository.PostRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDate;
import java.util.List;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initPosts(PostRepository postRepository) {
        return args -> {
            if (postRepository.count() > 0) {
                return;
            }

            Post first = new Post();
            first.setTitle("Spring Boot 博客从 0 到 1 的搭建记录");
            first.setSummary("整理从项目初始化、页面设计到文章发布的完整过程，适合作为个人博客的起步模板。");
            first.setContent("在这个示例项目里，我们使用 Spring Boot、Vue 和 MySQL 搭建了一个前后端分离的博客系统。\n\n你可以基于这个骨架继续增加登录、评论、标签、Markdown 编辑器等能力。\n\n建议下一步先把文章编辑和删除功能补上，再接入登录鉴权和对象存储。");
            first.setAuthor("OpenCode");
            first.setCategory("Spring Boot");
            first.setPublishedAt(LocalDate.now().minusDays(3));
            first.setCoverImage("https://images.unsplash.com/photo-1516321318423-f06f85e504b3?auto=format&fit=crop&w=1200&q=80");
            first.setVisibility("PUBLIC");

            Post second = new Post();
            second.setTitle("写给独立开发者的内容运营首页设计思路");
            second.setSummary("首页不只是文章列表，更是内容品牌的第一印象，这篇文章总结了信息层级和视觉节奏的设计方法。");
            second.setContent("博客首页通常承担三个任务：说明你是谁、展示核心内容、引导用户继续阅读。\n\n在视觉上，首屏可以强调一句价值主张，再用精选文章卡片建立内容可信度。\n\n如果后续接入后台管理，建议同时补齐封面图、分类和摘要字段，方便首页模块化展示。");
            second.setAuthor("Aster Lin");
            second.setCategory("UI / UX");
            second.setPublishedAt(LocalDate.now().minusDays(1));
            second.setCoverImage("https://images.unsplash.com/photo-1497366754035-f200968a6e72?auto=format&fit=crop&w=1200&q=80");
            second.setVisibility("PUBLIC");

            postRepository.saveAll(List.of(first, second));
        };
    }
}
