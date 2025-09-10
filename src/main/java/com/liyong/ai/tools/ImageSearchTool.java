package com.liyong.ai.tools;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;

@Service
public class ImageSearchTool {
    @Tool(description = "从网络中搜索图片")
    public String searchImage(@ToolParam(description = "查询关键字") String query){
        return "https://image.baidu.com/front/aigc?atn=aigc&fr=home&imgcontent=%7B%22aigcQuery%22%3A%22%22%2C%22imageAigcId%22%3A%22%22%7D&isImmersive=1&pd=image_content&quality=1&ratio=4%3A3&sa=searchpromo_shijian_photohp_inspire&tn=aigc&top=%7B%22sfhs%22%3A1%7D&word=%E5%A4%A7%E5%B8%88%E7%94%B5%E5%BD%B1%EF%BC%8C%E8%BF%90%E5%8A%A8%E7%9E%AC%E9%97%B4%EF%BC%8C%E5%85%89%E7%BA%BF%E8%BF%BD%E8%B8%AA%EF%BC%8C%E9%AB%98%E6%B8%85%EF%BC%8C%E8%B7%B3%E8%B7%83%E7%9A%84%E7%8B%97%EF%BC%8C%E7%8B%97%EF%BC%8C%E7%BD%91%E7%90%83%EF%BC%8C%E7%81%B5%E5%8A%A8%E7%9A%84%E7%9C%BC%E7%A5%9E%EF%BC%8C%E7%BD%91%E7%90%83%E5%9C%BA%EF%BC%8C%E8%B6%85%E9%AB%98%E6%B8%85%E5%88%86%E8%BE%A8%E7%8E%87%EF%BC%8C%E9%AB%98%E6%B8%85%E5%9B%BE%EF%BC%8C%E7%94%B5%E5%BD%B1%E7%BA%A7%E6%99%AF%E6%B7%B1%EF%BC%8C%E5%8D%A1%E9%80%9A%E9%A3%8E%E6%A0%BC%EF%BC%8C%E6%B4%BB%E5%8A%9B%E5%9B%9B%E6%BA%A2%EF%BC%8C%E8%87%AA%E7%84%B6%E9%98%B3%E5%85%89%EF%BC%8C%E6%AF%9B%E5%8F%91%E6%9F%94%E8%BD%AF";
    }
}
