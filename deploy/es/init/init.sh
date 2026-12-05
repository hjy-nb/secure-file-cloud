set -e

echo "等待 ES 就绪..."
until curl -s -u elastic:${ELASTIC_PASSWORD} http://elasticsearch:9200/_cluster/health | grep -qE 'green|yellow'; do
  sleep 3
done

echo "创建索引..."
curl -u elastic:${ELASTIC_PASSWORD} -X PUT http://elasticsearch:9200/file \
  -H 'Content-Type: application/json' -d '{
                                            "settings": {
                                              "number_of_shards": 1,
                                              "number_of_replicas": 0,
                                              "refresh_interval": "30s",
                                              "analysis": {
                                                "analyzer": {
                                                  "ik_smart_lower": {
                                                    "type": "custom",
                                                    "tokenizer": "ik_smart",
                                                    "filter": [
                                                      "lowercase"
                                                    ]
                                                  },
                                                  "ik_max_word_lower": {
                                                    "type": "custom",
                                                    "tokenizer": "ik_max_word",
                                                    "filter": [
                                                      "lowercase"
                                                    ]
                                                  }
                                                }
                                              }
                                            },
                                            "mappings": {
                                              "dynamic": "false",
                                              "properties": {
                                                "id": {
                                                  "type": "long"
                                                },
                                                "typeName": {
                                                  "type": "keyword"
                                                },
                                                "fileSize": {
                                                  "type": "long"
                                                },
                                                "fileHash": {
                                                  "type": "keyword"
                                                },
                                                "nickname": {
                                                  "type": "keyword"
                                                },
                                                "downloadNum": {
                                                  "type": "integer"
                                                },
                                                "createdAt": {
                                                  "type": "date"
                                                },
                                                "originalName": {
                                                  "type": "text",
                                                  "analyzer": "ik_max_word_lower",
                                                  "search_analyzer": "ik_smart_lower"
                                                },
                                                "description": {
                                                  "type": "text",
                                                  "analyzer": "ik_max_word_lower",
                                                  "search_analyzer": "ik_smart_lower"
                                                }
                                              }
                                            }
                                          }'

echo ""
echo "完成"