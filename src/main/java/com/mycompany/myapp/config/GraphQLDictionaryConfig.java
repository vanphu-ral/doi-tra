package com.mycompany.myapp.config;

import com.mycompany.myapp.domain.ChiTietXuatKhoResponse;
import com.mycompany.myapp.domain.DonBaoHanhResponse;
import com.mycompany.myapp.domain.Response;
import com.mycompany.myapp.domain.SanPhamResponse;
import com.mycompany.myapp.domain.TongHopNewResponse;
import com.mycompany.myapp.domain.TongHopResponse;
import com.mycompany.myapp.graphql.BienBanGroup;
import com.mycompany.myapp.graphql.GraphQLPages;
import com.mycompany.myapp.graphql.PageInfo;
import graphql.kickstart.tools.SchemaParserDictionary;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GraphQLDictionaryConfig {

    @Bean
    public SchemaParserDictionary schemaParserDictionary() {
        return new SchemaParserDictionary()
            .add("DonBaoHanhView", DonBaoHanhResponse.class)
            .add("SanPhamView", SanPhamResponse.class)
            .add("TongHopView", TongHopResponse.class)
            .add("TongHopNewView", TongHopNewResponse.class)
            .add("ChiTietXuatKhoView", ChiTietXuatKhoResponse.class)
            .add("ErrorCountResponse", Response.class)
            .add(BienBanGroup.class)
            .add(PageInfo.class)
            // Mỗi *Page = 1 class riêng (BiMap không cho nhiều tên → cùng 1 class)
            .add("TinhThanhPage", GraphQLPages.TinhThanhPage.class)
            .add("NhomSanPhamPage", GraphQLPages.NhomSanPhamPage.class)
            .add("SanPhamPage", GraphQLPages.SanPhamPage.class)
            .add("KhachHangPage", GraphQLPages.KhachHangPage.class)
            .add("NhomKhachHangPage", GraphQLPages.NhomKhachHangPage.class)
            .add("DonBaoHanhPage", GraphQLPages.DonBaoHanhPage.class)
            .add("ChiTietSanPhamTiepNhanPage", GraphQLPages.ChiTietSanPhamTiepNhanPage.class)
            .add("PhanLoaiChiTietTiepNhanPage", GraphQLPages.PhanLoaiChiTietTiepNhanPage.class)
            .add("DanhSachTinhTrangPage", GraphQLPages.DanhSachTinhTrangPage.class)
            .add("PhanTichSanPhamPage", GraphQLPages.PhanTichSanPhamPage.class)
            .add("PhanTichLoiPage", GraphQLPages.PhanTichLoiPage.class)
            .add("LoiPage", GraphQLPages.LoiPage.class)
            .add("NhomLoiPage", GraphQLPages.NhomLoiPage.class)
            .add("KhoPage", GraphQLPages.KhoPage.class)
            .add("ChungLoaiPage", GraphQLPages.ChungLoaiPage.class)
            .add("NganhPage", GraphQLPages.NganhPage.class)
            .add("MaBienBanPage", GraphQLPages.MaBienBanPage.class)
            .add("DonBaoHanhViewPage", GraphQLPages.DonBaoHanhViewPage.class)
            .add("TongHopViewPage", GraphQLPages.TongHopViewPage.class)
            .add("SanPhamViewPage", GraphQLPages.SanPhamViewPage.class)
            .add("DanhSachXuatKhoPage", GraphQLPages.DanhSachXuatKhoPage.class)
            .add("ChiTietXuatKhoViewPage", GraphQLPages.ChiTietXuatKhoViewPage.class)
            .add("TongHopNewViewPage", GraphQLPages.TongHopNewViewPage.class)
            .add("BienBanGroupPage", GraphQLPages.BienBanGroupPage.class);
    }
}
