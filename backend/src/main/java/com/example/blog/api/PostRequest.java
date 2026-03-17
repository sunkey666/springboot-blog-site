package com.example.blog.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class PostRequest {

    @NotBlank(message = "请输入文章标题")
    @Size(max = 120, message = "标题长度不能超过120个字符")
    private String title;

    @NotBlank(message = "请输入文章摘要")
    @Size(max = 240, message = "摘要长度不能超过240个字符")
    private String summary;

    @NotBlank(message = "请输入文章内容")
    private String content;

    @NotBlank(message = "请输入作者名")
    @Size(max = 60, message = "作者名长度不能超过60个字符")
    private String author;

    @NotBlank(message = "请输入分类")
    @Size(max = 40, message = "分类长度不能超过40个字符")
    private String category;

    @Size(max = 255, message = "封面图链接长度不能超过255个字符")
    private String coverImage;

    @Pattern(regexp = "PUBLIC|PRIVATE", message = "可见性必须是 PUBLIC 或 PRIVATE")
    private String visibility;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getCoverImage() {
        return coverImage;
    }

    public void setCoverImage(String coverImage) {
        this.coverImage = coverImage;
    }

    public String getVisibility() {
        return visibility;
    }

    public void setVisibility(String visibility) {
        this.visibility = visibility;
    }
}
