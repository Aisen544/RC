# -*- coding: utf-8 -*-
"""
Genre data model
"""


class Genre:
    """Genre model"""

    def __init__(self, name):
        self.name = name

    def to_dict(self):
        """Convert to dictionary"""
        return {
            "name": self.name
        }