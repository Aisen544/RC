# -*- coding: utf-8 -*-
"""
Actor data model
"""


class Actor:
    """Actor model"""

    def __init__(self, name, character_name=None, source="douban", source_id=None):
        self.name = name
        self.character_name = character_name
        self.source = source
        self.source_id = source_id

    def to_dict(self):
        """Convert to dictionary"""
        return {
            "name": self.name,
            "character_name": self.character_name,
            "source": self.source,
            "source_id": self.source_id
        }