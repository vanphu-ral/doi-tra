package com.mycompany.myapp.graphql;

import java.util.List;

/**
 * Nhóm biên bản theo đơn bảo hành (thay cho Map&lt;Long, List&gt; của REST).
 */
public class BienBanGroup {

    private Long donBaoHanhId;
    private List<com.mycompany.myapp.domain.MaBienBan> bienBans;

    public BienBanGroup() {}

    public BienBanGroup(Long donBaoHanhId, List<com.mycompany.myapp.domain.MaBienBan> bienBans) {
        this.donBaoHanhId = donBaoHanhId;
        this.bienBans = bienBans;
    }

    public Long getDonBaoHanhId() {
        return donBaoHanhId;
    }

    public void setDonBaoHanhId(Long donBaoHanhId) {
        this.donBaoHanhId = donBaoHanhId;
    }

    public List<com.mycompany.myapp.domain.MaBienBan> getBienBans() {
        return bienBans;
    }

    public void setBienBans(List<com.mycompany.myapp.domain.MaBienBan> bienBans) {
        this.bienBans = bienBans;
    }
}
