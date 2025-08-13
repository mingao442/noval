package io.github.xxyopen.novel.news.service.impl;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.ExcelWriter;
import com.alibaba.excel.write.metadata.WriteSheet;
import com.alibaba.excel.write.style.column.LongestMatchColumnWidthStyleStrategy;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.github.xxyopen.novel.common.constant.DatabaseConsts;
import io.github.xxyopen.novel.common.resp.RestResp;
import io.github.xxyopen.novel.news.dao.entity.NewsContent;
import io.github.xxyopen.novel.news.dao.entity.NewsInfo;
import io.github.xxyopen.novel.news.dao.mapper.NewsContentMapper;
import io.github.xxyopen.novel.news.dao.mapper.NewsInfoMapper;
import io.github.xxyopen.novel.news.dto.resp.NewsInfoRespDto;
import io.github.xxyopen.novel.news.manager.cache.NewsCacheManager;
import io.github.xxyopen.novel.news.service.NewsService;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * 新闻模块 服务实现类
 *
 * @author xiongxiaoyang
 * @date 2022/5/14
 */
@Service
@RequiredArgsConstructor
public class NewsServiceImpl extends ServiceImpl<NewsInfoMapper,NewsInfo> implements NewsService {

    private final NewsCacheManager newsCacheManager;

    private final NewsInfoMapper newsInfoMapper;

    private final NewsContentMapper newsContentMapper;

    @Override
    public RestResp<List<NewsInfoRespDto>> listLatestNews() {
        return RestResp.ok(newsCacheManager.listLatestNews());
    }

    @Override
    public RestResp<NewsInfoRespDto> getNews(Long id) {
        NewsInfo newsInfo = newsInfoMapper.selectById(id);
        QueryWrapper<NewsContent> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq(DatabaseConsts.NewsContentTable.COLUMN_NEWS_ID, id)
            .last(DatabaseConsts.SqlEnum.LIMIT_1.getSql());
        NewsContent newsContent = newsContentMapper.selectOne(queryWrapper);
        return RestResp.ok(NewsInfoRespDto.builder()
            .title(newsInfo.getTitle())
            .sourceName(newsInfo.getSourceName())
            .updateTime(newsInfo.getUpdateTime())
            .content(newsContent.getContent())
            .build());
    }

    @Override
    public RestResp<NewsInfoRespDto> export(HttpServletResponse response) {
        try {
            ServletOutputStream outputStream = response.getOutputStream();
            response.setContentType("application/vnd.ms-excel");
            response.setHeader("Content-disposition", "attachment;filename=news.xlsx");
            //待写详细搜索
           int count= newsContentMapper.count();
            ExcelWriter build = EasyExcel.write(outputStream).build();
            ArrayList<CompletableFuture> completableFutures = new ArrayList<>();
            QueryWrapper<NewsContent> newsContentQueryWrapper = new QueryWrapper<>();
            int pagesize=100000;
            for (int i=0;i<(count/pagesize)+1;i++){
                //此处应该是pagesize做深度分页，目前数据量不大，模拟使用
                QueryWrapper<NewsContent> wrapper = newsContentQueryWrapper.between("id", 1, 2);
                CompletableFuture.runAsync(
                        ()->{
                            //查询到需要导出的数据
                            List<NewsContent> newsContents = newsContentMapper.selectList(wrapper);
                            WriteSheet test = EasyExcel.writerSheet(0, "test").head(NewsContent.class)
                                    .registerWriteHandler(new LongestMatchColumnWidthStyleStrategy()).build();
                            build.write(newsContents,test);

                        }
                );
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return null;
    }
}
