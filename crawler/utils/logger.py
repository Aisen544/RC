"""
日志工具模块
提供统一的日志记录功能
"""

import logging
import os
from logging.handlers import RotatingFileHandler
from config import LOG_CONFIG


class Logger:
    """日志工具类"""

    _loggers = {}

    @classmethod
    def get_logger(cls, name: str = "crawler") -> logging.Logger:
        """
        获取日志记录器

        Args:
            name: 日志记录器名称

        Returns:
            logging.Logger: 日志记录器实例
        """
        if name in cls._loggers:
            return cls._loggers[name]

        logger = logging.getLogger(name)
        logger.setLevel(getattr(logging, LOG_CONFIG["level"]))

        # 避免重复添加handler
        if not logger.handlers:
            # 创建日志目录
            log_dir = os.path.dirname(LOG_CONFIG["file"])
            if log_dir and not os.path.exists(log_dir):
                os.makedirs(log_dir, exist_ok=True)

            # 文件处理器（支持日志轮转）
            file_handler = RotatingFileHandler(
                LOG_CONFIG["file"],
                maxBytes=LOG_CONFIG["max_bytes"],
                backupCount=LOG_CONFIG["backup_count"],
                encoding='utf-8'
            )
            file_handler.setLevel(logging.DEBUG)
            file_formatter = logging.Formatter(LOG_CONFIG["format"])
            file_handler.setFormatter(file_formatter)
            logger.addHandler(file_handler)

            # 控制台处理器
            console_handler = logging.StreamHandler()
            console_level = LOG_CONFIG.get("console_level", "INFO")
            console_handler.setLevel(getattr(logging, console_level))
            console_formatter = logging.Formatter(LOG_CONFIG["format"])
            console_handler.setFormatter(console_formatter)
            logger.addHandler(console_handler)

        cls._loggers[name] = logger
        return logger


# 默认日志记录器
default_logger = Logger.get_logger()