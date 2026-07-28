package com.mycompany.myapp.config;

import com.mycompany.myapp.domain.ChiTietXuatKhoResponse;
import com.mycompany.myapp.domain.DonBaoHanhResponse;
import com.mycompany.myapp.domain.Response;
import com.mycompany.myapp.domain.SanPhamResponse;
import com.mycompany.myapp.domain.TongHopNewResponse;
import com.mycompany.myapp.domain.TongHopResponse;
import com.mycompany.myapp.graphql.BienBanGroup;
import com.mycompany.myapp.graphql.PageInfo;
import com.mycompany.myapp.graphql.PagePayload;
import graphql.kickstart.tools.SchemaParserDictionary;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GraphQLDictionaryConfig {

    @Bean
    public SchemaParserDictionary schemaParserDictionary() {
        SchemaParserDictionary dictionary = new SchemaParserDictionary()
            .add("DonBaoHanhView", DonBaoHanhResponse.class)
            .add("SanPhamView", SanPhamResponse.class)
            .add("TongHopView", TongHopResponse.class)
            .add("TongHopNewView", TongHopNewResponse.class)
            .add("ChiTietXuatKhoView", ChiTietXuatKhoResponse.class)
            .add("ErrorCountResponse", Response.class)
            .add(BienBanGroup.class)
            .add(PageInfo.class)
            .add(PagePayload.class);

        // Mọi *Page type dùng chung PagePayload
        String[] pageTypes = {
            "TinhThanhPage",
            "NhomSanPhamPage",
            "SanPhamPage",
            "KhachHangPage",
            "NhomKhachHangPage",
            "DonBaoHanhPage",
            "ChiTietSanPhamTiepNhanPage",
            "PhanLoaiChiTietTiepNhanPage",
            "DanhSachTinhTrangPage",
            "PhanTichSanPhamPage",
            "PhanTichLoiPage",
            "LoiPage",
            "NhomLoiPage",
            "KhoPage",
            "ChungLoaiPage",
            "NganhPage",
            "MaBienBanPage",
            "DonBaoHanhViewPage",
            "TongHopViewPage",
            "SanPhamViewPage",
            "DanhSachXuatKhoPage",
            "ChiTietXuatKhoViewPage",
            "TongHopNewViewPage",
            "BienBanGroupPage",
        };
        for (String pageType : pageTypes) {
            dictionary.add(pageType, PagePayload.class);
        }
        return dictionary;
    }
}
