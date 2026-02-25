# -*- coding: utf-8 -*-
"""
测试Neo4j数据库连接
"""

from utils.logger import Logger
from config import DB_CONFIG

logger = Logger.get_logger("test")

try:
    from neo4j import GraphDatabase
    
    uri = DB_CONFIG["neo4j"]["uri"]
    user = DB_CONFIG["neo4j"]["user"]
    password = DB_CONFIG["neo4j"]["password"]
    
    logger.info(f"尝试连接Neo4j: {uri}")
    logger.info(f"用户名: {user}")
    
    driver = GraphDatabase.driver(uri, auth=(user, password))
    
    # 测试连接
    with driver.session() as session:
        result = session.run("RETURN 1 as num")
        record = result.single()
        logger.info(f"Neo4j连接成功！测试查询结果: {record['num']}")
        
        # 查询数据库信息
        result = session.run("CALL dbms.components() YIELD name, versions, edition")
        logger.info("Neo4j数据库信息:")
        for record in result:
            logger.info(f"  - {record['name']}: {record['versions']} {record['edition']}")
    
    driver.close()
    logger.info("Neo4j连接测试完成")
    
except Exception as e:
    logger.error(f"Neo4j连接失败: {e}")
    
    # 尝试第二个密码
    logger.info("尝试第二个密码...")
    try:
        password2 = "Anq@35426"
        driver = GraphDatabase.driver(uri, auth=(user, password2))
        
        with driver.session() as session:
            result = session.run("RETURN 1 as num")
            record = result.single()
            logger.info(f"Neo4j连接成功（使用密码2）！测试查询结果: {record['num']}")
        
        driver.close()
        logger.info("Neo4j连接测试完成（使用密码2）")
        
    except Exception as e2:
        logger.error(f"Neo4j连接失败（密码2）: {e2}")