/*
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License v1.0 which accompanies this distribution,
 * and is available at http://www.eclipse.org/legal/epl-v10.html
 *
 */
package org.openbmp.psqlquery;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.openbmp.parsed.EvpnPrefixPojo;

import static org.openbmp.psqlquery.PsqlFunctions.create_psql_array;


/**
 * Query for openbmp.parsed.evpn records into evpn_rib
 */
public class EvpnPrefixQuery extends Query {
    private static final int ROUTE_TYPE_IP_PREFIX = 5;

    private final List<EvpnPrefixPojo> records;

    public EvpnPrefixQuery(List<EvpnPrefixPojo> records) {
        this.records = records;
    }

    public String[] genInsertStatement() {
        String [] stmt = { " INSERT INTO evpn_rib (hash_id,peer_hash_id,base_attr_hash_id,route_type," +
                "rd,rd_type,origin_as,ethernet_tag_id,ethernet_segment_id,mac,mac_len,ip,ip_len," +
                "originating_router_ip,originating_router_ip_len,gw_ip,mpls_label_1,mpls_label_2," +
                "ext_community_list,timestamp,isWithdrawn,path_id,isPrePolicy,isAdjRibIn) " +
                " VALUES ",

                " ON CONFLICT (peer_hash_id,hash_id) DO UPDATE SET timestamp=excluded.timestamp," +
                        "base_attr_hash_id=CASE excluded.isWithdrawn WHEN true THEN evpn_rib.base_attr_hash_id ELSE excluded.base_attr_hash_id END," +
                        "origin_as=CASE excluded.isWithdrawn WHEN true THEN evpn_rib.origin_as ELSE excluded.origin_as END," +
                        "ext_community_list=CASE excluded.isWithdrawn WHEN true THEN evpn_rib.ext_community_list ELSE excluded.ext_community_list END," +
                        "isWithdrawn=excluded.isWithdrawn," +
                        "route_type=excluded.route_type,rd=excluded.rd,rd_type=excluded.rd_type," +
                        "ethernet_tag_id=excluded.ethernet_tag_id,ethernet_segment_id=excluded.ethernet_segment_id," +
                        "mac=excluded.mac,mac_len=excluded.mac_len,ip=excluded.ip,ip_len=excluded.ip_len," +
                        "originating_router_ip=excluded.originating_router_ip," +
                        "originating_router_ip_len=excluded.originating_router_ip_len," +
                        "gw_ip=excluded.gw_ip,mpls_label_1=excluded.mpls_label_1,mpls_label_2=excluded.mpls_label_2," +
                        "path_id=excluded.path_id," +
                        "isPrePolicy=excluded.isPrePolicy, isAdjRibIn=excluded.isAdjRibIn "
        };
        return stmt;
    }

    /**
     * Quote a string as a SQL literal, or null if empty
     */
    private static String strOrNull(String value, String cast) {
        if (value == null || value.length() == 0)
            return "null::" + cast;

        return "'" + value.replace("'", "''") + "'::" + cast;
    }

    public Map<String, String> genValuesStatement() {
        Map<String, String> values = new HashMap<>();

        for (EvpnPrefixPojo pojo: records) {
            StringBuilder sb = new StringBuilder();

            sb.append('(');
            sb.append(strOrNull(pojo.getHash(), "uuid")); sb.append(',');
            sb.append(strOrNull(pojo.getPeer_hash(), "uuid")); sb.append(',');
            sb.append(strOrNull(pojo.getBase_attr_hash(), "uuid")); sb.append(',');

            sb.append(pojo.getRoute_type()); sb.append("::smallint,");

            sb.append(strOrNull(pojo.getRd(), "varchar")); sb.append(',');
            sb.append(pojo.getRd_type()); sb.append("::smallint,");
            sb.append(pojo.getOrigin_asn()); sb.append(',');

            sb.append(strOrNull(pojo.getEthernet_tag_id_hex(), "varchar")); sb.append(',');
            sb.append(strOrNull(pojo.getEthernet_segment_identifier(), "varchar")); sb.append(',');

            sb.append(pojo.getMac_len() > 0 ? strOrNull(pojo.getMac(), "macaddr") : "null::macaddr");
            sb.append(',');
            sb.append(pojo.getMac_len()); sb.append("::smallint,");

            /*
             * For route type 5 (IP prefix) ip/ip_len is the advertised prefix.  For the other
             *    route types ip is a host address and ip_len is the address length in bits.
             */
            String ip = pojo.getIp();
            if (ip.length() > 0 && pojo.getRoute_type() == ROUTE_TYPE_IP_PREFIX)
                ip = ip + '/' + pojo.getIp_len();
            sb.append(strOrNull(ip, "inet")); sb.append(',');
            sb.append(pojo.getIp_len()); sb.append("::smallint,");

            sb.append(strOrNull(pojo.getOriginating_router_ip(), "inet")); sb.append(',');
            sb.append(pojo.getOriginating_router_ip_len()); sb.append("::smallint,");

            sb.append(strOrNull(pojo.getGw_ip(), "inet")); sb.append(',');

            sb.append(pojo.getMpls_label_1()); sb.append(',');
            sb.append(pojo.getMpls_label_2()); sb.append(',');

            if (pojo.getExt_community_list().length() > 0)
                sb.append(create_psql_array(pojo.getExt_community_list().split(" ")));
            else
                sb.append("null::varchar[]");
            sb.append(',');

            sb.append(strOrNull(pojo.getTimestamp(), "timestamp")); sb.append(',');
            sb.append(pojo.getWithdrawn()); sb.append(',');
            sb.append(pojo.getPath_id()); sb.append(',');
            sb.append(pojo.getPrePolicy()); sb.append("::boolean,");
            sb.append(pojo.getAdjRibIn()); sb.append("::boolean");

            sb.append(')');

            values.put(pojo.getHash(), sb.toString());
        }

        return values;
    }

}
