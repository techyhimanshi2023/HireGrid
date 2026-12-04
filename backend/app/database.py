from sqlalchemy import create_engine, inspect, text
from sqlalchemy.orm import declarative_base, sessionmaker
from sqlalchemy.pool import NullPool
from app.config import settings


def normalize_database_url(raw_url: str) -> str:
    """Ensure PostgreSQL URLs use the installed psycopg v3 SQLAlchemy dialect."""
    if raw_url.startswith("postgres://"):
        return raw_url.replace("postgres://", "postgresql+psycopg://", 1)
    if raw_url.startswith("postgresql://") and "+psycopg" not in raw_url:
        return raw_url.replace("postgresql://", "postgresql+psycopg://", 1)
    return raw_url


def _create_app_engine(raw_url: str):
    """Create a pooled SQLAlchemy engine for runtime FastAPI request handling."""
    db_url = normalize_database_url(raw_url)
    connect_args = {}
    engine_kwargs = {}

    if db_url.startswith("sqlite"):
        connect_args = {"check_same_thread": False}
    else:
        # Production PostgreSQL / Neon pooled connection settings
        engine_kwargs = {
            "pool_size": 10,
            "max_overflow": 20,
            "pool_pre_ping": True,
            "pool_recycle": 300,
        }

    return create_engine(
        db_url,
        connect_args=connect_args,
        echo=False,
        **engine_kwargs,
    )


def _create_migration_engine(raw_url: str):
    """Create a one-shot direct engine for DDL / schema initialization."""
    db_url = normalize_database_url(raw_url)
    if db_url.startswith("sqlite"):
        return create_engine(db_url, connect_args={"check_same_thread": False}, echo=False)
    return create_engine(db_url, poolclass=NullPool, echo=False)


# Runtime queries use the pooled DATABASE_URL
engine = _create_app_engine(settings.DATABASE_URL)

# Schema DDL / migrations prefer the direct DATABASE_URL_UNPOOLED when available
migration_engine = (
    _create_migration_engine(settings.DATABASE_URL_UNPOOLED)
    if settings.DATABASE_URL_UNPOOLED
    else engine
)

SessionLocal = sessionmaker(autocommit=False, autoflush=False, bind=engine)

Base = declarative_base()


def init_db():
    """Initialize database tables and apply lightweight additive column migrations."""
    Base.metadata.create_all(bind=migration_engine)
    inspector = inspect(migration_engine)
    if "candidate_profiles" in inspector.get_table_names():
        columns = {col["name"] for col in inspector.get_columns("candidate_profiles")}
        if "skills" not in columns:
            with migration_engine.begin() as conn:
                conn.execute(text("ALTER TABLE candidate_profiles ADD COLUMN skills TEXT"))


def get_db():
    """Dependency that provides a database session for request lifecycle."""
    db = SessionLocal()
    try:
        yield db
    finally:
        db.close()
