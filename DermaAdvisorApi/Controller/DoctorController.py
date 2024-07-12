from sqlalchemy import null, desc
from Model.Doctor import Doctor
from Model.Users import Users
from Model.Case import Case
from DBHandler import DBHandler
from DBHandler import return_session
import DBHandler
from flask import jsonify
import Extentions
from sqlalchemy.orm import exc
from sqlalchemy.exc import SQLAlchemyError
from Controller import UsersController
import logging
from flask import request


async def add_doctor(name, email, password, gender, dob, contact,
                     city, address, img_file, specialization,
                     experience):
    session = return_session()
    try:
        if img_file and img_file.filename != '':
            img_path = await Extentions.save_image(file=img_file, role='d', email=email)
        else:
            img_path = None

        user_entity = Users(session=0, name=name, email=email, password=password,
                            role='d', gender=gender, contact=contact, dob=dob, city=city,
                            address=address, img_path=img_path)
        session.add(user_entity)
        session.commit()

        print(f"User ID after commit: {user_entity.id}")

        doctor_entity = Doctor(user_id=user_entity.id, specialization=specialization,
                               experience=experience, isonline=0, rating=0, cases=0)
        session.add(doctor_entity)
        session.commit()

        return "Doctor added successfully", 200
    except Exception as ex:
        session.rollback()
        return {"error": str(ex)}, 500
    finally:
        session.close()


def get_all_doctor():
    session = return_session()
    try:
        doctors = session.query(Doctor).all()
        if not doctors:
            return 'Doctors not found', 404
        else:
            doc_data = {}
            for index, value in enumerate(doctors):
                user = session.query(Users).filter_by(id=value.user_id).first()
                data = {
                    "user_id": user.id,
                    "name": user.name,
                    "email": user.email,
                    "password": user.password,
                    "gender": user.gender,
                    "contact": user.contact,
                    "dob": user.dob.strftime('%Y/%m/%d') if user.dob else None,
                    "city": user.city,
                    "address": user.address,
                    "specialization": value.specialization,
                    "experience": value.experience,
                    "rating": value.rating,
                    "user_img": user.img_path,
                }
                doc_data[index] = data

            return doc_data, 200
    except Exception as ex:
        return {"error": str(ex)}, 500
    finally:
        session.close()


def get_doctor(user_id):
    session = return_session()

    try:
        doctor_data = session.query(Doctor).filter_by(user_id=user_id).first()
        doctor = {
            "id": doctor_data.id,
            "user_id": doctor_data.user_id,
            "name": doctor_data.name,
            "gender": doctor_data.gender,
            "dob": doctor_data.dob,
            "city": doctor_data.city,
            "address": doctor_data.address,
            "img_path": doctor_data.img_path,
            "specialization": doctor_data.specialization,
            "isonline": doctor_data.isonline,
            "session": doctor_data.session
        }
        return {"doctor": doctor}
    except Exception as ex:
        return {"error": str(ex)}, 500
    finally:
        session.close()


async def update_doctor(user_id, name, email, password, gender, contact,
                        dob, city, address, specialization, experience, img_file):
    session = return_session()
    try:
        if img_file and img_file.filename != '':
            img_path = await Extentions.save_image(file=img_file, role='d', email=email)
        else:
            img_path = ''

        user = session.query(Users).filter_by(id=user_id).first()
        doc = session.query(Doctor).filter_by(user_id=user.id)
        if user:
            user.name = name
            user.email = email
            user.password = password
            user.gender = gender
            user.contact = contact
            user.dob = dob
            user.city = city
            user.address = address
            if img_path:
                user.img_path = img_path
        if doc:
            doc.specialization = specialization
            doc.experience = experience

        session.commit()
        return "Doctor Updated Successfully", 200
    except SQLAlchemyError as ex:
        session.rollback()
        return {"error": str(ex)}, 500
    finally:
        session.close()


def get_online_status(userID):
    session = return_session()
    try:
        doc = session.query(Doctor).filter_by(user_id=userID).first()
        isonline = doc.isonline
        return jsonify(isonline), 200
    except SQLAlchemyError as ex:
        session.rollback()
        return {"error": str(ex)}, 500
    finally:
        session.close()


def change_online_status(userId, status):
    session = return_session()
    try:
        doc = session.query(Doctor).filter_by(user_id=userId).first()
        doc.isonline = status
        session.commit()
        return "status changed", 200
    except SQLAlchemyError as ex:
        session.rollback()
        return {"error": str(ex)}, 500
    finally:
        session.close()


def get_online_docs():
    session = return_session()
    try:
        online_docs = session.query(Doctor).filter_by(isonline=1, isbusy=0).order_by(desc(Doctor.rating)).all()
        if not online_docs:
            return 'Doctors not found', 404
        else:
            doc_data = {}
            for index, value in enumerate(online_docs):
                data = {
                    "did": value.id,
                    "user_id": value.user_id
                }
                doc_data[index] = data
        return doc_data, 200
    except SQLAlchemyError as ex:
        session.rollback()
        return {"error": str(ex)}, 500
    finally:
        session.close()


def request_doc(did, caseID):
    session = return_session()
    try:
        doc = session.query(Doctor).filter_by(id=did).first()
        if doc.isbusy == 0:
            doc.isbusy = 2
        else:
            return False, 404
    except SQLAlchemyError as ex:
        session.rollback()
        return {"error": str(ex)}, 500
    finally:
        session.close()


def assigg_case_doc(caseID):
    session = return_session()
    try:
        doc = session.query(Doctor).filter(Doctor.cases < 5, Doctor.isonline == 1).order_by(
            Doctor.cases.asc()).first()
        if doc:
            doc.cases += 1
            case = session.query(Case).filter_by(id=caseID).first()
            case.doctor_id = doc.id
            case.is_prescribed = 2
            session.commit()
            return "success", 200
        else:
            return "No Docs Found", 404
    except SQLAlchemyError as ex:
        session.rollback()
        return {"error": str(ex)}, 500
    finally:
        session.close()
