# -*- coding: utf-8 -*-
"""
Movie data model
"""

from datetime import datetime


class Movie:
    """Movie model"""

    def __init__(self, title, original_title=None, year=None, rating=None, rating_count=None,
                 runtime=None, release_date=None, overview=None, source="douban", source_id=None,
                 crawled_at=None, directors=None, actors=None, genres=None):
        # Basic information
        self.title = title
        self.original_title = original_title
        self.year = year

        # Rating information
        self.rating = rating
        self.rating_count = rating_count

        # Detailed information
        self.runtime = runtime
        self.release_date = release_date
        self.overview = overview

        # Metadata
        self.source = source
        self.source_id = source_id
        self.crawled_at = crawled_at

        # Related data
        self.directors = directors or []
        self.actors = actors or []
        self.genres = genres or []

    def to_dict(self):
        """Convert to dictionary"""
        return {
            "title": self.title,
            "original_title": self.original_title,
            "year": self.year,
            "rating": self.rating,
            "rating_count": self.rating_count,
            "runtime": self.runtime,
            "release_date": self.release_date,
            "overview": self.overview,
            "source": self.source,
            "source_id": self.source_id,
            "crawled_at": self.crawled_at.isoformat() if self.crawled_at else None,
            "directors": self.directors,
            "actors": self.actors,
            "genres": self.genres
        }


class MovieDetail(Movie):
    """Movie detail model"""

    def __init__(self, title, original_title=None, year=None, rating=None, rating_count=None,
                 runtime=None, release_date=None, overview=None, source="douban", source_id=None,
                 crawled_at=None, directors=None, actors=None, genres=None,
                 poster_url=None, countries=None, languages=None,
                 actor_details=None, director_details=None):
        super(MovieDetail, self).__init__(
            title, original_title, year, rating, rating_count,
            runtime, release_date, overview, source, source_id,
            crawled_at, directors, actors, genres
        )

        # Extended information
        self.poster_url = poster_url
        self.countries = countries or []
        self.languages = languages or []

        # Detailed actor information
        self.actor_details = actor_details or []

        # Detailed director information
        self.director_details = director_details or []

    def to_dict(self):
        """Convert to dictionary"""
        data = super(MovieDetail, self).to_dict()
        data.update({
            "poster_url": self.poster_url,
            "countries": self.countries,
            "languages": self.languages,
            "actor_details": [actor.to_dict() for actor in self.actor_details] if self.actor_details else None,
            "director_details": [director.to_dict() for director in self.director_details] if self.director_details else None
        })
        return data