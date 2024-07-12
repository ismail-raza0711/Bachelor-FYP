from DBHandler import DBHandler
from sqlalchemy import Column, Integer, Text, DATETIME, DATE


class CaseRX(DBHandler.Base):
    __tablename__ = 'case_rx'
    id = Column(Integer, primary_key=True)
    cid = Column(Integer)
    rx_order = Column(Integer)
    observation = Column(Text)
    drugs = Column(Text)
    next_appointment = Column(DATE)
    is_reviewed = Column(Integer)
