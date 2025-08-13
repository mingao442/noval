package io.github.xxyopen.novel.news.service;

import com.baomidou.mybatisplus.extension.service.IService;
import io.github.xxyopen.novel.common.resp.RestResp;
import io.github.xxyopen.novel.news.dao.entity.NewsInfo;
import io.github.xxyopen.novel.news.dto.resp.NewsInfoRespDto;
import jakarta.servlet.http.HttpServletResponse;

import java.util.List;

/**
 * 新闻模块 服务类
 *
 * @author xiongxiaoyang
 * @date 2022/5/14
 */
public interface NewsService extends IService<NewsInfo> {

    /**
     * 最新新闻列表查询
     *
     * @return 新闻列表
     */
    RestResp<List<NewsInfoRespDto>> listLatestNews();

    /**
     * 新闻信息查询
     *
     * @param id 新闻ID
     * @return 新闻信息
     */
    RestResp<NewsInfoRespDto> getNews(Long id);

    RestResp<NewsInfoRespDto> export(HttpServletResponse response);
}
