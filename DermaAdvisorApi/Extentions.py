import os
from flask import Flask, send_file
from werkzeug.utils import secure_filename
from DBHandler import return_session
from rout import app
from Model.Users import Users
import mimetypes
import urllib.parse
import socket


UPLOAD_FOLDER = 'Data/'
app.config['UPLOAD_FOLDER'] = UPLOAD_FOLDER


# try:

# except Exception as ex:
#   session.rollback()
#  return {"error": str(ex)}, 500
# finally:
#   session.rollback()
def email_exists(email):
    session = return_session()
    existing_doctor = session.query(Users).filter_by(email=email).first()
    session.close()
    return existing_doctor is not None


def allowed_file(filename):
    # Check if the file extension is allowed
    ALLOWED_EXTENSIONS = {'jpg', 'jpeg', '.png'}
    return '.' in filename and filename.rsplit('.', 1)[1].lower() in ALLOWED_EXTENSIONS


async def save_image(file):
    # Save the uploaded file to the specified folder
    if file and allowed_file(file.filename):
        filename = secure_filename(file.filename)
        filepath = os.path.join(app.config['UPLOAD_FOLDER'], filename)
        file.save(filepath)
        return filepath
    else:
        raise ValueError("Invalid file or file extension not allowed")


async def save_image(file, role, email):
    # Save the uploaded file to the specified folder
    if file and allowed_file(file.filename):
        filename = secure_filename(file.filename)
        filename = f"{role}_{email}_{filename}"
        filepath = os.path.join(app.config['UPLOAD_FOLDER'], filename)
        file.save(filepath)
        return filepath
    else:
        raise ValueError("Invalid file or file extension not allowed")


def get_image(image_path):
    if os.path.exists(image_path):
        with open(image_path, 'rb') as img_file:
            # Read the image file
            img_data = img_file.read()
            return img_data
    else:
        return None

