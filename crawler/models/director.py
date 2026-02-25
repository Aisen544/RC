# -*- coding: utf-8 -*-
"""
Director data model
"""


class Director:
    """Director model"""

    def __init__(self, name, source="douban", source_id=None):
        self.name = name
        self.source = source
        self.source_id = source_id

    def to_dict(self):
        """Convert to dictionary"""
        return {
            "name": self.name,
            "source": self.source,
            "source_id": self.source_id
        }