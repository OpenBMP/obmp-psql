/*
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License v1.0 which accompanies this distribution,
 * and is available at http://www.eclipse.org/legal/epl-v10.html
 *
 */
package org.openbmp.parsed;

import java.math.BigInteger;

/**
 * POJO for openbmp.parsed.evpn record (message bus API 1.8)
 */
public class EvpnPrefixPojo {
    private Boolean isWithdrawn = false;            // action
    private BigInteger sequence = BigInteger.ZERO;
    private String hash = "";
    private String router_hash = "";
    private String router_ip = "";
    private String base_attr_hash = "";
    private String peer_hash = "";
    private String peer_ip = "";
    private Long peer_asn = 0L;
    private String timestamp = "";
    private String origin = "";
    private String as_path = "";
    private Integer as_path_len = 0;
    private Long origin_asn = 0L;
    private String next_hop = "";
    private Long med = 0L;
    private Long local_pref = 0L;
    private String aggregator = "";
    private String community_list = "";
    private String ext_community_list = "";
    private String cluster_list = "";
    private Boolean isAtomicAggregate = false;
    private Boolean isNextHopIpv4 = false;
    private String originator_id = "";
    private Long path_id = 0L;
    private Boolean isPrePolicy = true;
    private Boolean isAdjRibIn = true;
    private String rd = "";
    private Integer rd_type = 0;
    private Integer originating_router_ip_len = 0;
    private String originating_router_ip = "";
    private String ethernet_tag_id_hex = "";
    private String ethernet_segment_identifier = "";
    private Integer mac_len = 0;
    private String mac = "";
    private Integer ip_len = 0;
    private String ip = "";
    private Long mpls_label_1 = 0L;
    private Long mpls_label_2 = 0L;
    private String large_community_list = "";
    private Integer route_type = 0;                 // 0 = unknown (collector API < 1.8)
    private String gw_ip = "";

    public Boolean getWithdrawn() { return isWithdrawn; }
    public void setWithdrawn(Boolean withdrawn) { isWithdrawn = withdrawn; }

    public BigInteger getSequence() { return sequence; }
    public void setSequence(BigInteger sequence) { this.sequence = sequence; }

    public String getHash() { return hash; }
    public void setHash(String hash) { this.hash = hash; }

    public String getRouter_hash() { return router_hash; }
    public void setRouter_hash(String router_hash) { this.router_hash = router_hash; }

    public String getRouter_ip() { return router_ip; }
    public void setRouter_ip(String router_ip) { this.router_ip = router_ip; }

    public String getBase_attr_hash() { return base_attr_hash; }
    public void setBase_attr_hash(String base_attr_hash) { this.base_attr_hash = base_attr_hash; }

    public String getPeer_hash() { return peer_hash; }
    public void setPeer_hash(String peer_hash) { this.peer_hash = peer_hash; }

    public String getPeer_ip() { return peer_ip; }
    public void setPeer_ip(String peer_ip) { this.peer_ip = peer_ip; }

    public Long getPeer_asn() { return peer_asn; }
    public void setPeer_asn(Long peer_asn) { this.peer_asn = peer_asn; }

    public String getTimestamp() { return timestamp; }
    public void setTimestamp(String timestamp) { this.timestamp = timestamp; }

    public String getOrigin() { return origin; }
    public void setOrigin(String origin) { this.origin = origin; }

    public String getAs_path() { return as_path; }
    public void setAs_path(String as_path) { this.as_path = as_path; }

    public Integer getAs_path_len() { return as_path_len; }
    public void setAs_path_len(Integer as_path_len) { this.as_path_len = as_path_len; }

    public Long getOrigin_asn() { return origin_asn; }
    public void setOrigin_asn(Long origin_asn) { this.origin_asn = origin_asn; }

    public String getNext_hop() { return next_hop; }
    public void setNext_hop(String next_hop) { this.next_hop = next_hop; }

    public Long getMed() { return med; }
    public void setMed(Long med) { this.med = med; }

    public Long getLocal_pref() { return local_pref; }
    public void setLocal_pref(Long local_pref) { this.local_pref = local_pref; }

    public String getAggregator() { return aggregator; }
    public void setAggregator(String aggregator) { this.aggregator = aggregator; }

    public String getCommunity_list() { return community_list; }
    public void setCommunity_list(String community_list) { this.community_list = community_list; }

    public String getExt_community_list() { return ext_community_list; }
    public void setExt_community_list(String ext_community_list) { this.ext_community_list = ext_community_list; }

    public String getCluster_list() { return cluster_list; }
    public void setCluster_list(String cluster_list) { this.cluster_list = cluster_list; }

    public Boolean getAtomicAggregate() { return isAtomicAggregate; }
    public void setAtomicAggregate(Boolean atomicAggregate) { isAtomicAggregate = atomicAggregate; }

    public Boolean getNextHopIpv4() { return isNextHopIpv4; }
    public void setNextHopIpv4(Boolean nextHopIpv4) { isNextHopIpv4 = nextHopIpv4; }

    public String getOriginator_id() { return originator_id; }
    public void setOriginator_id(String originator_id) { this.originator_id = originator_id; }

    public Long getPath_id() { return path_id; }
    public void setPath_id(Long path_id) { this.path_id = path_id; }

    public Boolean getPrePolicy() { return isPrePolicy; }
    public void setPrePolicy(Boolean prePolicy) { isPrePolicy = prePolicy; }

    public Boolean getAdjRibIn() { return isAdjRibIn; }
    public void setAdjRibIn(Boolean adjRibIn) { isAdjRibIn = adjRibIn; }

    public String getRd() { return rd; }
    public void setRd(String rd) { this.rd = rd; }

    public Integer getRd_type() { return rd_type; }
    public void setRd_type(Integer rd_type) { this.rd_type = rd_type; }

    public Integer getOriginating_router_ip_len() { return originating_router_ip_len; }
    public void setOriginating_router_ip_len(Integer len) { this.originating_router_ip_len = len; }

    public String getOriginating_router_ip() { return originating_router_ip; }
    public void setOriginating_router_ip(String ip) { this.originating_router_ip = ip; }

    public String getEthernet_tag_id_hex() { return ethernet_tag_id_hex; }
    public void setEthernet_tag_id_hex(String ethernet_tag_id_hex) { this.ethernet_tag_id_hex = ethernet_tag_id_hex; }

    public String getEthernet_segment_identifier() { return ethernet_segment_identifier; }
    public void setEthernet_segment_identifier(String esi) { this.ethernet_segment_identifier = esi; }

    public Integer getMac_len() { return mac_len; }
    public void setMac_len(Integer mac_len) { this.mac_len = mac_len; }

    public String getMac() { return mac; }
    public void setMac(String mac) { this.mac = mac; }

    public Integer getIp_len() { return ip_len; }
    public void setIp_len(Integer ip_len) { this.ip_len = ip_len; }

    public String getIp() { return ip; }
    public void setIp(String ip) { this.ip = ip; }

    public Long getMpls_label_1() { return mpls_label_1; }
    public void setMpls_label_1(Long mpls_label_1) { this.mpls_label_1 = mpls_label_1; }

    public Long getMpls_label_2() { return mpls_label_2; }
    public void setMpls_label_2(Long mpls_label_2) { this.mpls_label_2 = mpls_label_2; }

    public String getLarge_community_list() { return large_community_list; }
    public void setLarge_community_list(String large_community_list) { this.large_community_list = large_community_list; }

    public Integer getRoute_type() { return route_type; }
    public void setRoute_type(Integer route_type) { this.route_type = route_type; }

    public String getGw_ip() { return gw_ip; }
    public void setGw_ip(String gw_ip) { this.gw_ip = gw_ip; }
}
