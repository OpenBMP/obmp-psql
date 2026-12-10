/*
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License v1.0 which accompanies this distribution,
 * and is available at http://www.eclipse.org/legal/epl-v10.html
 *
 */
package org.openbmp.parsed;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;

/**
 * TSV processor for openbmp.parsed.evpn messages
 *      Produces a list of EvpnPrefixPojo for each record in the message.
 *
 *      Field numbers follow the collector MESSAGE_BUS_API.md evpn object.  Collector API 1.8
 *      added field 41 (route type) and 42 (gateway IP); field 40 (large communities) is only
 *      emitted starting with 1.8 as well.  Older records (39 fields) are still accepted.
 */
public class EvpnPrefix {
    private static final Logger logger = LogManager.getFormatterLogger(EvpnPrefix.class.getName());

    // Minimum number of fields in a record (collector API < 1.8)
    private static final int MIN_FIELDS = 39;

    public List<EvpnPrefixPojo> records;            // Parsed records

    /**
     * Constructor
     *
     * @param data          Ascii/String TSV records delimited by newline
     */
    public EvpnPrefix(String data) {
        records = parseData(data);
    }

    List<EvpnPrefixPojo> parseData(String data) {
        List<EvpnPrefixPojo> results = new ArrayList<>();

        for (String record: data.split("\n")) {
            if (record.length() > 3) {
                EvpnPrefixPojo entry = parseRecord(record);
                if (entry != null)
                    results.add(entry);
            }
        }

        return results;
    }

    private static Long toLong(String value) {
        return value.length() != 0 ? Long.valueOf(value) : 0L;
    }

    private static Integer toInt(String value) {
        return value.length() != 0 ? Integer.valueOf(value) : 0;
    }

    private static Boolean toBool(String value) {
        return value.equals("1");
    }

    /**
     * Parse a single TSV record
     *
     * @param data      TSV record
     * @return  Parsed record or null if the record is invalid
     */
    EvpnPrefixPojo parseRecord(String data) {
        String[] f = data.split("\t", -1);

        if (f.length < MIN_FIELDS) {
            logger.warn("Skipping evpn record, expected at least %d fields but got %d", MIN_FIELDS, f.length);
            return null;
        }

        EvpnPrefixPojo evpn = new EvpnPrefixPojo();

        try {
            evpn.setWithdrawn(!f[0].equals("add"));
            evpn.setSequence(new BigInteger(f[1]));
            evpn.setHash(f[2]);
            evpn.setRouter_hash(f[3]);
            evpn.setRouter_ip(f[4]);
            evpn.setBase_attr_hash(f[5]);
            evpn.setPeer_hash(f[6]);
            evpn.setPeer_ip(f[7]);
            evpn.setPeer_asn(toLong(f[8]));
            evpn.setTimestamp(f[9]);
            evpn.setOrigin(f[10]);
            evpn.setAs_path(f[11]);
            evpn.setAs_path_len(toInt(f[12]));
            evpn.setOrigin_asn(toLong(f[13]));
            evpn.setNext_hop(f[14]);
            evpn.setMed(toLong(f[15]));
            evpn.setLocal_pref(toLong(f[16]));
            evpn.setAggregator(f[17]);
            evpn.setCommunity_list(f[18]);
            evpn.setExt_community_list(f[19]);
            evpn.setCluster_list(f[20]);
            evpn.setAtomicAggregate(toBool(f[21]));
            evpn.setNextHopIpv4(toBool(f[22]));
            evpn.setOriginator_id(f[23]);
            evpn.setPath_id(toLong(f[24]));
            evpn.setPrePolicy(toBool(f[25]));
            evpn.setAdjRibIn(toBool(f[26]));
            evpn.setRd(f[27]);
            evpn.setRd_type(toInt(f[28]));
            evpn.setOriginating_router_ip_len(toInt(f[29]));
            evpn.setOriginating_router_ip(f[30]);
            evpn.setEthernet_tag_id_hex(f[31]);
            evpn.setEthernet_segment_identifier(f[32]);
            evpn.setMac_len(toInt(f[33]));
            evpn.setMac(f[34]);
            evpn.setIp_len(toInt(f[35]));
            evpn.setIp(f[36]);
            evpn.setMpls_label_1(toLong(f[37]));
            evpn.setMpls_label_2(toLong(f[38]));

            if (f.length > 39)
                evpn.setLarge_community_list(f[39]);
            if (f.length > 40)
                evpn.setRoute_type(toInt(f[40]));
            if (f.length > 41)
                evpn.setGw_ip(f[41]);

        } catch (Exception ex) {
            logger.warn("Skipping invalid evpn record: %s", ex.getMessage());
            return null;
        }

        if (evpn.getHash().length() == 0 || evpn.getPeer_hash().length() == 0) {
            logger.warn("Skipping evpn record without hash or peer hash");
            return null;
        }

        return evpn;
    }
}
