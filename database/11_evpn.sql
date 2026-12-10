-- -----------------------------------------------------------------------
-- EVPN (RFC 7432 route types 1-4, RFC 9136 route type 5)
--
--   Written to be safe to apply to an existing database:
--      psql < 11_evpn.sql
-- -----------------------------------------------------------------------

--
-- Table structure for evpn rib
--
--   route_type:    1 = Ethernet Auto-Discovery, 2 = MAC/IP Advertisement,
--                  3 = Inclusive Multicast Ethernet Tag, 4 = Ethernet Segment,
--                  5 = IP Prefix, 0 = unknown (collector message API < 1.8)
--   ip:            Route type 5 is the advertised prefix (ip_len is the prefix length).
--                  Route type 2 is the host address (ip_len is the address length in bits).
--   mpls_label_1:  Label or VNI (VXLAN, RFC 8365)
--
CREATE TABLE IF NOT EXISTS evpn_rib (
	                       hash_id                    uuid                NOT NULL,
	                       base_attr_hash_id          uuid,
	                       peer_hash_id               uuid                NOT NULL,
	                       route_type                 smallint            NOT NULL DEFAULT 0,
	                       rd                         varchar(128),
	                       rd_type                    smallint,
	                       origin_as                  bigint,
	                       ethernet_tag_id            varchar(16),
	                       ethernet_segment_id        varchar(255),
	                       mac                        macaddr,
	                       mac_len                    smallint,
	                       ip                         inet,
	                       ip_len                     smallint,
	                       originating_router_ip      inet,
	                       originating_router_ip_len  smallint,
	                       gw_ip                      inet,
	                       mpls_label_1               bigint,
	                       mpls_label_2               bigint,
	                       ext_community_list         varchar(50)[],
	                       timestamp                  timestamp(6)        without time zone default (now() at time zone 'utc') NOT NULL,
	                       first_added_timestamp      timestamp(6)        without time zone default (now() at time zone 'utc') NOT NULL,
	                       isWithdrawn                boolean             NOT NULL DEFAULT false,
	                       path_id                    bigint,
	                       isPrePolicy                boolean             NOT NULL DEFAULT true,
	                       isAdjRibIn                 boolean             NOT NULL DEFAULT true,
	                       PRIMARY KEY (peer_hash_id, hash_id)
);

CREATE INDEX IF NOT EXISTS evpn_rib_hash_id_idx ON evpn_rib (hash_id);
CREATE INDEX IF NOT EXISTS evpn_rib_timestamp_idx ON evpn_rib (timestamp);
CREATE INDEX IF NOT EXISTS evpn_rib_route_type_idx ON evpn_rib (route_type);
CREATE INDEX IF NOT EXISTS evpn_rib_rd_idx ON evpn_rib (rd);
CREATE INDEX IF NOT EXISTS evpn_rib_base_attr_hash_id_idx ON evpn_rib (base_attr_hash_id);
CREATE INDEX IF NOT EXISTS evpn_rib_mac_idx ON evpn_rib (mac);
CREATE INDEX IF NOT EXISTS evpn_rib_ip_idx ON evpn_rib USING GIST (ip inet_ops);
CREATE INDEX IF NOT EXISTS evpn_rib_ext_community_list_idx ON evpn_rib USING GIN (ext_community_list array_ops);
CREATE INDEX IF NOT EXISTS evpn_rib_mpls_label_1_idx ON evpn_rib (mpls_label_1);

ALTER TABLE evpn_rib SET (autovacuum_analyze_threshold = 1000);
ALTER TABLE evpn_rib SET (autovacuum_vacuum_threshold = 2000);
ALTER TABLE evpn_rib SET (autovacuum_vacuum_cost_limit = 200);
ALTER TABLE evpn_rib SET (autovacuum_vacuum_cost_delay = 10);

--
-- Table structure for evpn rib history
--
CREATE TABLE IF NOT EXISTS evpn_rib_log (
	                           id                         bigserial           NOT NULL,
	                           base_attr_hash_id          uuid,
	                           timestamp                  timestamp(6)        without time zone default (now() at time zone 'utc') NOT NULL,
	                           peer_hash_id               uuid                NOT NULL,
	                           route_type                 smallint            NOT NULL DEFAULT 0,
	                           rd                         varchar(128),
	                           origin_as                  bigint,
	                           ethernet_tag_id            varchar(16),
	                           ethernet_segment_id        varchar(255),
	                           mac                        macaddr,
	                           ip                         inet,
	                           ip_len                     smallint,
	                           gw_ip                      inet,
	                           mpls_label_1               bigint,
	                           ext_community_list         varchar(50)[],
	                           isPrePolicy                boolean             NOT NULL DEFAULT true,
	                           isAdjRibIn                 boolean             NOT NULL DEFAULT true,
	                           isWithdrawn                boolean             NOT NULL
) TABLESPACE timeseries;

CREATE INDEX IF NOT EXISTS evpn_rib_log_ip_idx ON evpn_rib_log USING GIST (ip inet_ops);
CREATE INDEX IF NOT EXISTS evpn_rib_log_mac_idx ON evpn_rib_log (mac);
CREATE INDEX IF NOT EXISTS evpn_rib_log_rd_idx ON evpn_rib_log (rd);
CREATE INDEX IF NOT EXISTS evpn_rib_log_peer_hash_id_idx ON evpn_rib_log (peer_hash_id);
CREATE INDEX IF NOT EXISTS evpn_rib_log_base_attr_hash_id_idx ON evpn_rib_log (base_attr_hash_id);

SELECT create_hypertable('evpn_rib_log', 'timestamp', chunk_time_interval => interval '1 hours',
                         if_not_exists => true);
SELECT add_retention_policy('evpn_rib_log', INTERVAL '2 months', if_not_exists => true);


--
-- EVPN Views
--
DROP VIEW IF EXISTS v_evpn_routes CASCADE;
CREATE VIEW v_evpn_routes AS
SELECT  CASE WHEN length(rtr.name) > 0 THEN rtr.name ELSE host(rtr.ip_address) END AS RouterName,
        CASE WHEN length(p.name) > 0 THEN p.name ELSE host(p.peer_addr) END AS PeerName,
        r.route_type AS RouteType,
        CASE r.route_type WHEN 1 THEN 'Ethernet Auto-Discovery'
                          WHEN 2 THEN 'MAC/IP Advertisement'
                          WHEN 3 THEN 'Inclusive Multicast Ethernet Tag'
                          WHEN 4 THEN 'Ethernet Segment'
                          WHEN 5 THEN 'IP Prefix'
                          ELSE 'Unknown' END AS RouteTypeName,
        r.rd, r.ethernet_tag_id AS EthernetTagId, r.ethernet_segment_id AS ESI,
        r.mac AS MAC, r.ip AS IP, r.ip_len AS IPLen, r.gw_ip AS GatewayIP,
        r.originating_router_ip AS OriginatingRouterIP,
        r.mpls_label_1 AS Label1, r.mpls_label_2 AS Label2,
        attr.origin AS Origin,r.origin_as AS Origin_AS,attr.med AS MED,
        attr.local_pref AS LocalPref,attr.next_hop AS NH,attr.as_path AS AS_Path,
        attr.as_path_count AS ASPath_Count,attr.community_list AS Communities,
        r.ext_community_list AS ExtCommunities,attr.large_community_list AS LargeCommunities,
        attr.cluster_list AS ClusterList,
        attr.aggregator AS Aggregator,p.peer_addr AS PeerAddress, p.peer_as AS PeerASN,
        p.isIPv4 as isPeerIPv4, p.isL3VPNpeer as isPeerVPN,
        r.timestamp AS LastModified, r.first_added_timestamp as FirstAddedTimestamp,
        r.path_id,
        r.hash_id as rib_hash_id,
        r.base_attr_hash_id as base_hash_id, r.peer_hash_id, rtr.hash_id as router_hash_id,r.isWithdrawn,
        r.isPrePolicy,r.isAdjRibIn
FROM evpn_rib r
	     JOIN bgp_peers p ON (r.peer_hash_id = p.hash_id)
	     JOIN base_attrs attr ON (attr.hash_id = r.base_attr_hash_id and attr.peer_hash_id = r.peer_hash_id)
	     JOIN routers rtr ON (p.router_hash_id = rtr.hash_id);

DROP VIEW IF EXISTS v_evpn_routes_history CASCADE;
CREATE VIEW v_evpn_routes_history AS
SELECT  r.id,CASE WHEN length(rtr.name) > 0 THEN rtr.name ELSE host(rtr.ip_address) END AS RouterName,
        CASE WHEN length(p.name) > 0 THEN p.name ELSE host(p.peer_addr) END AS PeerName,
        r.route_type AS RouteType,
        r.rd, r.ethernet_tag_id AS EthernetTagId, r.ethernet_segment_id AS ESI,
        r.mac AS MAC, r.ip AS IP, r.ip_len AS IPLen, r.gw_ip AS GatewayIP,
        r.mpls_label_1 AS Label1,
        attr.origin AS Origin,r.origin_as AS Origin_AS,attr.med AS MED,
        attr.local_pref AS LocalPref,attr.next_hop AS NH,attr.as_path AS AS_Path,
        attr.as_path_count AS ASPath_Count,attr.community_list AS Communities,
        r.ext_community_list AS ExtCommunities,attr.large_community_list AS LargeCommunities,
        p.peer_addr AS PeerAddress, p.peer_as AS PeerASN,
        r.timestamp AS LastModified,
        r.base_attr_hash_id as base_hash_id, r.peer_hash_id, rtr.hash_id as router_hash_id,
        CASE WHEN r.iswithdrawn THEN 'Withdrawn' ELSE 'Advertised' END as event,
        r.isPrePolicy,r.isAdjRibIn
FROM evpn_rib_log r
	     JOIN bgp_peers p ON (r.peer_hash_id = p.hash_id)
	     JOIN base_attrs attr ON (attr.hash_id = r.base_attr_hash_id and attr.peer_hash_id = r.peer_hash_id)
	     JOIN routers rtr ON (p.router_hash_id = rtr.hash_id);

---
--- EVPN Triggers
---
CREATE OR REPLACE FUNCTION t_evpn_rib_update()
	RETURNS trigger AS $$
BEGIN
	IF (new.isWithdrawn) THEN
		INSERT INTO evpn_rib_log (isWithdrawn,base_attr_hash_id,peer_hash_id,route_type,rd,origin_as,
		                          ethernet_tag_id,ethernet_segment_id,mac,ip,ip_len,gw_ip,mpls_label_1,
		                          ext_community_list,timestamp,isPrePolicy,isAdjRibIn)
		VALUES (true,old.base_attr_hash_id,new.peer_hash_id,new.route_type,new.rd,old.origin_as,
		        new.ethernet_tag_id,new.ethernet_segment_id,new.mac,new.ip,new.ip_len,new.gw_ip,new.mpls_label_1,
		        old.ext_community_list,new.timestamp,new.isPrePolicy,new.isAdjRibIn);
	ELSE
		INSERT INTO evpn_rib_log (isWithdrawn,base_attr_hash_id,peer_hash_id,route_type,rd,origin_as,
		                          ethernet_tag_id,ethernet_segment_id,mac,ip,ip_len,gw_ip,mpls_label_1,
		                          ext_community_list,timestamp,isPrePolicy,isAdjRibIn)
		VALUES (false,new.base_attr_hash_id,new.peer_hash_id,new.route_type,new.rd,new.origin_as,
		        new.ethernet_tag_id,new.ethernet_segment_id,new.mac,new.ip,new.ip_len,new.gw_ip,new.mpls_label_1,
		        new.ext_community_list,new.timestamp,new.isPrePolicy,new.isAdjRibIn);
	END IF;

	RETURN NEW;
END;
$$ LANGUAGE plpgsql;

DROP TRIGGER IF EXISTS upd_evpn_rib ON evpn_rib;
CREATE TRIGGER upd_evpn_rib AFTER UPDATE ON evpn_rib
	FOR EACH ROW
	WHEN ((new.isWithdrawn <> old.isWithdrawn) OR
	      (not new.isWithdrawn AND new.base_attr_hash_id <> old.base_attr_hash_id))
EXECUTE PROCEDURE t_evpn_rib_update();
