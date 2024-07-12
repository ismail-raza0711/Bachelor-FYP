from DBHandler import DBHandler
from sqlalchemy import Column, Integer, DATETIME, Text, Float, String, DATE


class Case(DBHandler.Base):
    __tablename__ = 'case'
    id = Column(Integer, primary_key=True)
    patient_id = Column(Integer)
    doctor_id = Column(Integer)
    disease_id = Column(Integer)
    confidence = Column(String)
    is_prescribed = Column(Integer)
    is_rated = Column(Integer)
    app_response = Column(Integer)
    rx_id = Column(Integer)
    date_time = Column(DATETIME)
    img_path = Column(Text)
    rating = Column(Integer)
    rate_disease = Column(String(50))
    rate_observation = Column(Text)
